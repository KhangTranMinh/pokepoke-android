package com.khangtm.pokepoke.feature.appupdate.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import javax.inject.Inject

internal fun interface RefreshAppConfigUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class RefreshAppConfigUseCaseImpl @Inject constructor(
    private val repository: AppUpdateRepository,
) : RefreshAppConfigUseCase {
    override suspend fun invoke(): AppResult<Unit> = repository.refreshConfig().toAppResult()
}
