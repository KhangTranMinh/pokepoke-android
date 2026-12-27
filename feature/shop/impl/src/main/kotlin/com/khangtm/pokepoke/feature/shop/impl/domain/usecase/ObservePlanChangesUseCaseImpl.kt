package com.khangtm.pokepoke.feature.shop.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.shop.api.ObservePlanChangesUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.repository.SubscriptionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class ObservePlanChangesUseCaseImpl @Inject constructor(
    private val repository: SubscriptionRepository,
) : ObservePlanChangesUseCase {
    override fun invoke(): Flow<AppResult<Int>> = repository.observePlanChanges().toAppResult()
}
