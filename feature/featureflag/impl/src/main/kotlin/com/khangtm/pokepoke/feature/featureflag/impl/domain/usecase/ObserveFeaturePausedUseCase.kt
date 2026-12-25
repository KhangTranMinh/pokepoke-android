package com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.featureflag.impl.domain.repository.FeatureFlagRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** True while the "This feature is paused" notice still has to be shown. */
internal fun interface ObserveFeaturePausedUseCase {
    operator fun invoke(): Flow<AppResult<Boolean>>
}

internal class ObserveFeaturePausedUseCaseImpl @Inject constructor(
    private val repository: FeatureFlagRepository,
) : ObserveFeaturePausedUseCase {

    override fun invoke(): Flow<AppResult<Boolean>> = repository.observePausedNotice().map { it.toAppResult() }
}
