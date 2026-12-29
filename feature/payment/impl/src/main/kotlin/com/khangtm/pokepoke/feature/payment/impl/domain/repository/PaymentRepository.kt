package com.khangtm.pokepoke.feature.payment.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.payment.impl.domain.model.CreditPack
import com.khangtm.pokepoke.feature.payment.impl.domain.model.Payment
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentCheckout
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentProgress
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PendingPayment
import kotlinx.coroutines.flow.Flow

/**
 * What the backend sells, and the one payment without a result (saved on the device) with the last answers about it (in
 * memory). Everything saved belongs to a user; one is only ever given their own.
 */
internal interface PaymentRepository {
    suspend fun getCreditPacks(): DataResult<List<CreditPack>>

    suspend fun createPayment(requestId: String, productId: String): DataResult<PaymentCheckout>

    suspend fun getPayment(paymentId: String): DataResult<Payment>

    fun observeProgress(userId: String): Flow<DataResult<PaymentProgress>>

    suspend fun getPending(userId: String): DataResult<PendingPayment?>

    /**
     * Keeps [checkout] as the pending payment of `currentUserId`, instead of any other. False when [userId] is no
     * longer the signed-in one: nothing is saved then. [credits] is what the pack pressed has, if it is that one.
     */
    suspend fun savePending(
        userId: String,
        checkout: PaymentCheckout,
        credits: Int?,
        currentUserId: suspend () -> String?,
    ): DataResult<Boolean>

    /**
     * Takes an answer about the pending payment of [userId]; a final one ends it. A success is kept until it is told,
     * also one of a payment replaced meanwhile. False when the answer was dropped.
     */
    suspend fun saveAnswer(userId: String, payment: Payment): DataResult<Boolean>

    /** A payment that was final as soon as it was created. */
    suspend fun saveResult(userId: String, payment: Payment, credits: Int?): DataResult<Unit>

    /** The server does not have the pending payment [paymentId]. */
    suspend fun forgetPending(paymentId: String): DataResult<Unit>

    /** The user was told about the success of [paymentId]. */
    suspend fun dismissResult(paymentId: String): DataResult<Unit>

    suspend fun clear(): DataResult<Unit>
}
