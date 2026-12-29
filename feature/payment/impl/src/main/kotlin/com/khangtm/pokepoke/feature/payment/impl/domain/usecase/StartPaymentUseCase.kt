package com.khangtm.pokepoke.feature.payment.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.map
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.payment.impl.domain.isOutdatedPlan
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentStatus
import com.khangtm.pokepoke.feature.payment.impl.domain.repository.PaymentRepository
import javax.inject.Inject

/**
 * Creates the payment of one press on "buy" ([requestId], sent again when that press is retried; [credits] of a pack)
 * and keeps it before its page is opened. The value is the page to open, or null when there is nothing to open: the payment already ended, or
 * another user is signed in.
 */
internal interface StartPaymentUseCase {
    suspend operator fun invoke(requestId: String, productId: String, credits: Int? = null): AppResult<String?>
}

internal class StartPaymentUseCaseImpl @Inject constructor(
    private val repository: PaymentRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
    private val refreshCredit: RefreshCreditUseCase,
    private val refreshSubscription: RefreshSubscriptionUseCase,
) : StartPaymentUseCase {

    override suspend fun invoke(requestId: String, productId: String, credits: Int?): AppResult<String?> {
        val userId = observeAuthState.currentUserId() ?: return AppResult.Success(null)
        val checkout = when (val created = repository.createPayment(requestId, productId)) {
            is DataResult.Success -> created.value
            is DataResult.Failure -> {
                val refused = created.toAppResult().map { null }
                // "Already subscribed": the plan on screen is old.
                if (refused.isOutdatedPlan) refreshSubscription()
                return refused
            }
        }
        if (observeAuthState.currentUserId() != userId) return AppResult.Success(null)
        // The server may answer with another product's payment (one being processed): the pack pressed is not it.
        val bought = credits.takeIf { checkout.payment.productId == productId }
        if (checkout.payment.status.isFinal) {
            val saved = repository.saveResult(userId, checkout.payment, bought)
            if (checkout.payment.status == PaymentStatus.SUCCEEDED) refreshCredit()
            if (PlanId.of(checkout.payment.productId) != null) refreshSubscription()
            return saved.toAppResult().map { null }
        }
        return repository.savePending(userId, checkout, bought) { observeAuthState.currentUserId() }.toAppResult()
            .map { isSaved -> checkout.checkoutUrl.takeIf { isSaved } }
    }
}
