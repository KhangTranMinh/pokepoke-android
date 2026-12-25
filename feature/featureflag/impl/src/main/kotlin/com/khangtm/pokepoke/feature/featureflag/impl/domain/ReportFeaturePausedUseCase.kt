package com.khangtm.pokepoke.feature.featureflag.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import javax.inject.Inject

/** Asks for the "This feature is paused" notice to be shown. */
internal fun interface ReportFeaturePausedUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class ReportFeaturePausedUseCaseImpl @Inject constructor(
    private val repository: FeatureFlagRepository,
) : ReportFeaturePausedUseCase {

    override suspend fun invoke(): AppResult<Unit> = repository.setPausedNotice(true).toAppResult()
}
