package com.khangtm.pokepoke.feature.payment.impl.domain.usecase

import com.khangtm.pokepoke.feature.payment.impl.domain.alsoReloadIfOutdated
import com.khangtm.pokepoke.feature.payment.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.payment.impl.domain.repository.SubscriptionRepository
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import javax.inject.Inject

/** Switches to [PlanId] from the next period on; the current plan keeps it instead. */
internal interface ChangePlanUseCase {
    suspend operator fun invoke(planId: PlanId): AppResult<Unit>
}

internal class ChangePlanUseCaseImpl @Inject constructor(
    private val repository: SubscriptionRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
) : ChangePlanUseCase {
    override suspend fun invoke(planId: PlanId): AppResult<Unit> {
        val userId = observeAuthState.currentUserId() ?: return AppResult.Success(Unit)
        return repository.changePlan(userId, planId) { observeAuthState.currentUserId() }.toAppResult()
            .alsoReloadIfOutdated(repository, userId, observeAuthState)
    }
}
