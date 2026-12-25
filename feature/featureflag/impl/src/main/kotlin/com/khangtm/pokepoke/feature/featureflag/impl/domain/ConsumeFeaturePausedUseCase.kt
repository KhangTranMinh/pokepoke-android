package com.khangtm.pokepoke.feature.featureflag.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import javax.inject.Inject

/** The notice was shown. */
internal fun interface ConsumeFeaturePausedUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class ConsumeFeaturePausedUseCaseImpl @Inject constructor(
    private val repository: FeatureFlagRepository,
) : ConsumeFeaturePausedUseCase {

    override suspend fun invoke(): AppResult<Unit> = repository.setPausedNotice(false).toAppResult()
}
