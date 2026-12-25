package com.khangtm.pokepoke.feature.analytics.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.analytics.api.SetTrackingEnabledUseCase
import com.khangtm.pokepoke.feature.analytics.impl.domain.UsageRecorder
import javax.inject.Inject

internal class SetTrackingEnabledUseCaseImpl @Inject constructor(
    private val recorder: UsageRecorder,
) : SetTrackingEnabledUseCase {
    override suspend fun invoke(enabled: Boolean): AppResult<Unit> = recorder.setSharing(enabled)
}
