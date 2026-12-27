package com.khangtm.pokepoke.feature.shop.impl.domain.usecase

import com.khangtm.pokepoke.feature.shop.impl.domain.model.ShopPlans
import com.khangtm.pokepoke.feature.shop.impl.domain.repository.SubscriptionRepository
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import javax.inject.Inject

/** The plans on sale and what they give. */
internal interface GetPlansUseCase {
    suspend operator fun invoke(): AppResult<ShopPlans>
}

internal class GetPlansUseCaseImpl @Inject constructor(
    private val repository: SubscriptionRepository,
) : GetPlansUseCase {
    override suspend fun invoke(): AppResult<ShopPlans> = repository.getPlans().toAppResult()
}
