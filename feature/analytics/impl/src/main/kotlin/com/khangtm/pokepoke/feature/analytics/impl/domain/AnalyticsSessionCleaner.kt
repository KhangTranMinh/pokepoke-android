package com.khangtm.pokepoke.feature.analytics.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import javax.inject.Inject

/**
 * Logout starts a new usage session, so one session has at most one user. The queue is kept: the events of the user who
 * left are still sent, without a Bearer.
 */
internal class AnalyticsSessionCleaner @Inject constructor(
    private val recorder: UsageRecorder,
) : SessionCleaner {
    override suspend fun clear(): AppResult<Unit> = recorder.startNewSession()
}
