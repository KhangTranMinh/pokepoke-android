package com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository.InAppMessagePendingRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal fun interface ObserveInAppMessagePendingUseCase {
    operator fun invoke(): Flow<AppResult<Long>>
}

internal class ObserveInAppMessagePendingUseCaseImpl @Inject constructor(
    private val repository: InAppMessagePendingRepository,
) : ObserveInAppMessagePendingUseCase {
    override fun invoke(): Flow<AppResult<Long>> = repository.observe().toAppResult()
}
