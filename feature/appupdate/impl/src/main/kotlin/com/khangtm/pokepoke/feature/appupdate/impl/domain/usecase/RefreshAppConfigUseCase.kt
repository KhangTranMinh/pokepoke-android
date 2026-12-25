package com.khangtm.pokepoke.feature.appupdate.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.appupdate.impl.domain.repository.AppUpdateRepository
import javax.inject.Inject

internal fun interface RefreshAppConfigUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class RefreshAppConfigUseCaseImpl @Inject constructor(
    private val repository: AppUpdateRepository,
) : RefreshAppConfigUseCase {
    override suspend fun invoke(): AppResult<Unit> = repository.refreshConfig().toAppResult()
}
