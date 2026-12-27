package com.khangtm.pokepoke.feature.payment.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.map
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentStatus
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.payment.impl.domain.repository.PaymentRepository
import com.khangtm.pokepoke.feature.payment.impl.domain.repository.SubscriptionRepository
import javax.inject.Inject

/**
 * Asks the server about the pending payment of the signed-in user, the only way the app learns how it went. A final
 * answer ends it; a successful one reloads the credit balance, and one about a plan reloads the subscription. Does nothing when there is none.
 */
internal interface CheckPaymentUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class CheckPaymentUseCaseImpl @Inject constructor(
    private val repository: PaymentRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
    private val refreshCredit: RefreshCreditUseCase,
    private val refreshSubscription: RefreshSubscriptionUseCase,
    private val subscriptions: SubscriptionRepository,
) : CheckPaymentUseCase {

    override suspend fun invoke(): AppResult<Unit> {
        val userId = observeAuthState.currentUserId() ?: return AppResult.Success(Unit)
        val pending = when (val saved = repository.getPending(userId)) {
            is DataResult.Success -> saved.value ?: return AppResult.Success(Unit)
            is DataResult.Failure -> return saved.toAppResult().map { }
        }
        return when (val answer = repository.getPayment(pending.paymentId)) {
            is DataResult.Success -> {
                // Another user signed in while the request was on its way: the answer is nobody's.
                if (observeAuthState.currentUserId() != userId) return AppResult.Success(Unit)
                val taken = repository.saveAnswer(userId, answer.value)
                val isNewSuccess = answer.value.status == PaymentStatus.SUCCEEDED &&
                    taken is DataResult.Success && taken.value
                if (isNewSuccess) refreshCredit()
                // Canceled and expired too: a plan payment is canceled when the server already has that plan.
                val planEnded = answer.value.status.isFinal && PlanId.of(answer.value.productId) != null
                if (planEnded && taken is DataResult.Success && taken.value) {
                    val seen = subscriptions.planChangeCount
                    refreshSubscription()
                    // The plan was not read before, or could not be read now: others still have to ask again.
                    subscriptions.countPlanChange(since = seen)
                }
                taken.toAppResult().map { }
            }
            is DataResult.Failure -> if (answer.error == DataError.NotFound) {
                // Gone with the account that made it.
                repository.forgetPending(pending.paymentId).toAppResult()
            } else {
                answer.toAppResult().map { }
            }
        }
    }
}
