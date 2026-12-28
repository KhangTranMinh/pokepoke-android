package com.khangtm.pokepoke.feature.payment.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.asDataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.core.storage.api.KeyValueStoreFactory
import com.khangtm.pokepoke.feature.payment.impl.data.local.SavedPayment
import com.khangtm.pokepoke.feature.payment.impl.data.remote.PaymentBody
import com.khangtm.pokepoke.feature.payment.impl.data.remote.PaymentDto
import com.khangtm.pokepoke.feature.payment.impl.data.remote.PaymentApi
import com.khangtm.pokepoke.feature.payment.impl.domain.model.CreditPack
import com.khangtm.pokepoke.feature.payment.impl.domain.model.Payment
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentCheckout
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentProgress
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentStatus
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
import kotlinx.serialization.json.Json

/** Must be a singleton: the last answers live in memory. */
internal class PaymentRepositoryImpl @Inject constructor(
    storeFactory: KeyValueStoreFactory,
    private val api: PaymentApi,
    private val errorCodeParser: HttpErrorCodeParser,
) : PaymentRepository {

    private data class Answers(val userId: String? = null, val latest: Payment? = null, val result: Payment? = null)

    private val store = storeFactory.create(STORE_NAME)
    private val answers = MutableStateFlow(Answers())

    /** Guards the writes: an answer must not come back after its payment was replaced or cleared. */
    private val lock = Mutex()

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
        combine(store.observeString(KEY), answers) { saved, known ->
            val pending = decode(saved)?.takeIf { it.userId == userId }
            val mine = known.takeIf { it.userId == userId } ?: Answers()
            PaymentProgress(pending, mine.latest?.takeIf { it.id == pending?.paymentId }, mine.result)
        }.asDataResult { DataError.Local.Read(it) }

    override suspend fun getPending(userId: String): DataResult<PendingPayment?> =
        dataResultOf({ DataError.Local.Read(it) }) { readPending()?.takeIf { it.userId == userId } }

    override suspend fun savePending(
        userId: String,
        checkout: PaymentCheckout,
        currentUserId: suspend () -> String?,
    ): DataResult<Boolean> = dataResultOf({ DataError.Local.Write(it) }) {
        lock.withLock {
            if (currentUserId() != userId) return@withLock false
            val payment = checkout.payment
            val saved = SavedPayment(userId, payment.id)
            answers.value = Answers(userId, latest = payment, result = resultOf(userId))
            store.putString(KEY, Json.encodeToString(SavedPayment.serializer(), saved))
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
                    answers.value = answers.value.copy(result = payment)
                } else if (payment.status.isFinal) {
                    answers.value = Answers(userId, result = successOr(userId, payment))
                    store.remove(KEY)
                } else {
                    answers.value = Answers(userId, latest = payment, result = resultOf(userId))
                }
                true
            }
        }

    override suspend fun saveResult(userId: String, payment: Payment): DataResult<Unit> =
        dataResultOf({ DataError.Local.Write(it) }) {
            lock.withLock {
                answers.value = Answers(userId, result = successOr(userId, payment))
                store.remove(KEY)
            }
        }

    override suspend fun forgetPending(paymentId: String): DataResult<Unit> =
        dataResultOf({ DataError.Local.Write(it) }) {
            lock.withLock {
                if (readPending()?.paymentId == paymentId) {
                    answers.value = answers.value.copy(latest = null)
                    store.remove(KEY)
                }
            }
        }

    override suspend fun dismissResult(): DataResult<Unit> = dataResultOf({ DataError.Unexpected(it) }) {
        lock.withLock { answers.value = answers.value.copy(result = null) }
    }

    override suspend fun clear(): DataResult<Unit> = dataResultOf({ DataError.Local.Write(it) }) {
        lock.withLock {
            answers.value = Answers()
            // Nothing to write on most sign-outs: only a saved payment is removed.
            if (store.observeString(KEY).first() != null) store.remove(KEY)
        }
    }

    /** A success not yet dismissed stays, whatever is answered about a later payment. */
    private fun resultOf(userId: String): Payment? = answers.value.takeIf { it.userId == userId }?.result

    private fun successOr(userId: String, payment: Payment): Payment? =
        payment.takeIf { it.status == PaymentStatus.SUCCEEDED } ?: resultOf(userId)

    private suspend fun readPending(): PendingPayment? = decode(store.observeString(KEY).first())

    /** A value this version cannot read counts as none. */
    private fun decode(saved: String?): PendingPayment? {
        if (saved == null) return null
        return try {
            val value = Json.decodeFromString(SavedPayment.serializer(), saved)
            PendingPayment(value.userId, value.paymentId)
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
    }
}
