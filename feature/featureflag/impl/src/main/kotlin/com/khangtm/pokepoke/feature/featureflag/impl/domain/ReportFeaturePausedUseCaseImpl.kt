package com.khangtm.pokepoke.feature.featureflag.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.featureflag.api.ReportFeaturePausedUseCase
import javax.inject.Inject

internal class ReportFeaturePausedUseCaseImpl @Inject constructor(
    private val repository: FeatureFlagRepository,
) : ReportFeaturePausedUseCase {

    override suspend fun invoke(): AppResult<Unit> = repository.setPausedNotice(true).toAppResult()
}
