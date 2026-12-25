package com.khangtm.pokepoke.feature.analytics.api

import com.khangtm.pokepoke.core.common.AppResult

/**
 * Puts [event] in the queue of the current usage session. Nothing is stored when the user turned sharing off or the
 * `event_tracking` flag is off. Calls keep their order.
 */
fun interface TrackEventUseCase {
    suspend operator fun invoke(event: AnalyticsEvent): AppResult<Unit>
}
