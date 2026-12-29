package com.khangtm.pokepoke.feature.payment.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.asDataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.core.storage.api.KeyValueStoreFactory
import com.khangtm.pokepoke.feature.payment.impl.data.local.SavedPayment
import com.khangtm.pokepoke.feature.payment.impl.data.local.SavedSuccess
import com.khangtm.pokepoke.feature.payment.impl.data.remote.PaymentBody
import com.khangtm.pokepoke.feature.payment.impl.data.remote.PaymentDto
import com.khangtm.pokepoke.feature.payment.impl.data.remote.PaymentApi
import com.khangtm.pokepoke.feature.payment.impl.domain.model.CreditPack
import com.khangtm.pokepoke.feature.payment.impl.domain.model.Payment
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentCheckout
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentProgress
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentStatus
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentSuccess
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PendingPayment
import com.khangtm.pokepoke.feature.payment.impl.domain.repository.PaymentRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** Must be a singleton: the last answers live in memory. */
internal class PaymentRepositoryImpl @Inject constructor(
    storeFactory: KeyValueStoreFactory,
    private val api: PaymentApi,
    private val errorCodeParser: HttpErrorCodeParser,
) : PaymentRepository {

    private data class Answers(val userId: String? = null, val latest: Payment? = null)

    private val store = storeFactory.create(STORE_NAME)
    private val answers = MutableStateFlow(Answers())

    /** Guards the writes: an answer must not come back after its payment was replaced or cleared. */
    private val lock = Mutex()
    private val successesSerializer = ListSerializer(SavedSuccess.serializer())

    /** Credits of the packs paid since the app started, for one replaced by another press. Under [lock]. */
    private val creditsById = mutableMapOf<String, Int>()

    /** Successes already told: an answer still on its way does not tell one again. Under [lock]. */
    private val told = mutableSetOf<String>()

    override suspend fun getCreditPacks(): DataResult<List<CreditPack>> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            api.catalog().creditPacks.map { CreditPack(it.id, it.credits, it.priceVnd) }
        }

    override suspend fun createPayment(requestId: String, productId: String): DataResult<PaymentCheckout> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            val dto = api.createPayment(PaymentBody(requestId, productId))
            PaymentCheckout(dto.payment.toPayment(), dto.checkoutUrl)
        }

    override suspend fun getPayment(paymentId: String): DataResult<Payment> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) { api.payment(paymentId).payment.toPayment() }

    override fun observeProgress(userId: String): Flow<DataResult<PaymentProgress>> =
        combine(store.observeString(KEY), store.observeString(SUCCESS_KEY), answers) { saved, successes, known ->
            val pending = decode(saved)?.takeIf { it.userId == userId }
            val latest = known.latest?.takeIf { known.userId == userId && it.id == pending?.paymentId }
            val success = decodeSuccesses(successes).firstOrNull { it.userId == userId }
            PaymentProgress(pending, latest, success?.toDomain())
        }.asDataResult { DataError.Local.Read(it) }

    override suspend fun getPending(userId: String): DataResult<PendingPayment?> =
        dataResultOf({ DataError.Local.Read(it) }) { readPending()?.takeIf { it.userId == userId } }

    override suspend fun savePending(
        userId: String,
        checkout: PaymentCheckout,
        credits: Int?,
        currentUserId: suspend () -> String?,
    ): DataResult<Boolean> = dataResultOf({ DataError.Local.Write(it) }) {
        lock.withLock {
            if (currentUserId() != userId) return@withLock false
            val payment = checkout.payment
            val previous = readPending()?.takeIf { it.userId == userId && it.paymentId == payment.id }
            val known = credits ?: previous?.credits
            if (known != null) creditsById[payment.id] = known
            answers.value = Answers(userId, latest = payment)
            store.putString(KEY, Json.encodeToString(SavedPayment.serializer(), SavedPayment(userId, payment.id, known)))
            true
        }
    }

    override suspend fun saveAnswer(userId: String, payment: Payment): DataResult<Boolean> =
        dataResultOf({ DataError.Local.Write(it) }) {
            lock.withLock {
                val pending = readPending()
                if (pending?.userId != userId) return@withLock false
                if (pending.paymentId != payment.id) {
                    // Another press replaced it while it was asked about: a success is still told.
                    if (payment.status != PaymentStatus.SUCCEEDED) return@withLock false
                    addSuccess(userId, payment, creditsById[payment.id])
                } else if (payment.status.isFinal) {
                    // Kept before the pending one goes: whatever stops the app between the two, it is not lost.
                    if (payment.status == PaymentStatus.SUCCEEDED) addSuccess(userId, payment, pending.credits)
                    answers.value = Answers()
                    store.remove(KEY)
                } else {
                    answers.value = Answers(userId, latest = payment)
                }
                true
            }
        }

    override suspend fun saveResult(userId: String, payment: Payment, credits: Int?): DataResult<Unit> =
        dataResultOf({ DataError.Local.Write(it) }) {
            lock.withLock {
                if (payment.status == PaymentStatus.SUCCEEDED) {
                    addSuccess(userId, payment, credits ?: creditsById[payment.id])
                }
                answers.value = Answers()
                store.remove(KEY)
            }
        }

    override suspend fun forgetPending(paymentId: String): DataResult<Unit> =
        dataResultOf({ DataError.Local.Write(it) }) {
            lock.withLock {
                if (readPending()?.paymentId == paymentId) {
                    answers.value = Answers()
                    store.remove(KEY)
                }
            }
        }

    override suspend fun dismissResult(paymentId: String): DataResult<Unit> =
        dataResultOf({ DataError.Local.Write(it) }) {
            lock.withLock {
                told += paymentId
                val left = readSuccesses().filterNot { it.paymentId == paymentId }
                if (left.isEmpty()) store.remove(SUCCESS_KEY) else putSuccesses(left)
            }
        }

    override suspend fun clear(): DataResult<Unit> = dataResultOf({ DataError.Local.Write(it) }) {
        lock.withLock {
            answers.value = Answers()
            creditsById.clear()
            told.clear()
            // Nothing to write on most sign-outs: only what is saved is removed.
            listOf(KEY, SUCCESS_KEY).forEach { if (store.observeString(it).first() != null) store.remove(it) }
        }
    }

    /** Once per payment: not again while it waits, nor after it was told. Only under [lock]. */
    private suspend fun addSuccess(userId: String, payment: Payment, credits: Int?) {
        val saved = readSuccesses()
        if (payment.id in told || saved.any { it.paymentId == payment.id }) return
        putSuccesses(saved + SavedSuccess(userId, payment.id, payment.productId, credits, payment.creditBalance))
    }

    private suspend fun readSuccesses(): List<SavedSuccess> = decodeSuccesses(store.observeString(SUCCESS_KEY).first())

    private suspend fun putSuccesses(successes: List<SavedSuccess>) =
        store.putString(SUCCESS_KEY, Json.encodeToString(successesSerializer, successes))

    private fun decodeSuccesses(saved: String?): List<SavedSuccess> {
        if (saved == null) return emptyList()
        return try {
            Json.decodeFromString(successesSerializer, saved)
        } catch (e: SerializationException) {
            emptyList()
        }
    }

    private fun SavedSuccess.toDomain() = PaymentSuccess(paymentId, productId, credits, creditBalance)

    private suspend fun readPending(): PendingPayment? = decode(store.observeString(KEY).first())

    /** A value this version cannot read counts as none. */
    private fun decode(saved: String?): PendingPayment? {
        if (saved == null) return null
        return try {
            val value = Json.decodeFromString(SavedPayment.serializer(), saved)
            PendingPayment(value.userId, value.paymentId, value.credits)
        } catch (e: SerializationException) {
            null
        }
    }

    private fun PaymentDto.toPayment() = Payment(
        id = id,
        productId = productId,
        status = PaymentStatus.entries.firstOrNull { it.name.lowercase() == status } ?: PaymentStatus.PENDING,
        creditBalance = creditBalance,
    )

    internal companion object {
        const val STORE_NAME = "payment"
        const val KEY = "pending_payment"
        const val SUCCESS_KEY = "payment_successes"
    }
}
