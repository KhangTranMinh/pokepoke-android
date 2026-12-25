package com.khangtm.pokepoke.feature.appupdate.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.appupdate.impl.domain.repository.AppUpdateRepository
import javax.inject.Inject

/** Hides the "update available" banner of [version] for good; a newer version shows it again. */
internal fun interface DismissAppUpdateUseCase {
    suspend operator fun invoke(version: String): AppResult<Unit>
}

internal class DismissAppUpdateUseCaseImpl @Inject constructor(
    private val repository: AppUpdateRepository,
) : DismissAppUpdateUseCase {
    override suspend fun invoke(version: String): AppResult<Unit> = repository.dismissVersion(version).toAppResult()
}
