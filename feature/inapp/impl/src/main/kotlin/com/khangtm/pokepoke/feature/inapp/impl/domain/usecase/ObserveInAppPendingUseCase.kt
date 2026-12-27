package com.khangtm.pokepoke.feature.inapp.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.inapp.impl.domain.repository.InAppPendingRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal fun interface ObserveInAppPendingUseCase {
    operator fun invoke(): Flow<AppResult<Long>>
}

internal class ObserveInAppPendingUseCaseImpl @Inject constructor(
    private val repository: InAppPendingRepository,
) : ObserveInAppPendingUseCase {
    override fun invoke(): Flow<AppResult<Long>> = repository.observe().toAppResult()
}
