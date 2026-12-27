package com.khangtm.pokepoke.feature.shop.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.shop.api.GetPlanTierUseCase
import com.khangtm.pokepoke.feature.shop.api.PlanTier
import com.khangtm.pokepoke.feature.shop.impl.domain.model.tier
import javax.inject.Inject
import kotlinx.coroutines.flow.first

internal class GetPlanTierUseCaseImpl @Inject constructor(
    private val refreshSubscription: RefreshSubscriptionUseCase,
    private val observeSubscription: ObserveSubscriptionUseCase,
) : GetPlanTierUseCase {
    override suspend fun invoke(): AppResult<PlanTier?> {
        val asked = refreshSubscription()
        if (asked is AppResult.Failure) return asked
        return when (val kept = observeSubscription().first()) {
            is AppResult.Success -> AppResult.Success(kept.value?.tier())
            is AppResult.Failure -> kept
        }
    }
}
