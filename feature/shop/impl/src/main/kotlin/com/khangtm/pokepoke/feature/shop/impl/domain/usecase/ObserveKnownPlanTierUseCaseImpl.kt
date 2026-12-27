package com.khangtm.pokepoke.feature.shop.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.map
import com.khangtm.pokepoke.feature.shop.api.ObserveKnownPlanTierUseCase
import com.khangtm.pokepoke.feature.shop.api.PlanTier
import com.khangtm.pokepoke.feature.shop.impl.domain.model.tier
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class ObserveKnownPlanTierUseCaseImpl @Inject constructor(
    private val observeSubscription: ObserveSubscriptionUseCase,
) : ObserveKnownPlanTierUseCase {
    override fun invoke(): Flow<AppResult<PlanTier?>> =
        observeSubscription().map { result -> result.map { it?.tier() } }
}
