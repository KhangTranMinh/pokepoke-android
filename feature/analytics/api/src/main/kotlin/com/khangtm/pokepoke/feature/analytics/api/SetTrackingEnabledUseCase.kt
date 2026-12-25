package com.khangtm.pokepoke.feature.analytics.api

import com.khangtm.pokepoke.core.common.AppResult

/** Off: the queue is cleared and `X-Session-Id` is no longer sent. On again: a new usage session starts. */
fun interface SetTrackingEnabledUseCase {
    suspend operator fun invoke(enabled: Boolean): AppResult<Unit>
}
