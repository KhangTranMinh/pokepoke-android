package com.khangtm.pokepoke.feature.analytics.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.ApplicationScope
import com.khangtm.pokepoke.core.common.IoDispatcher
import com.khangtm.pokepoke.core.common.map
import com.khangtm.pokepoke.feature.analytics.api.AnalyticsEvent
import com.khangtm.pokepoke.feature.analytics.api.TrackEventUseCase
import com.khangtm.pokepoke.feature.analytics.impl.domain.UsageRecorder
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class TrackEventUseCaseImpl @Inject constructor(
    private val recorder: UsageRecorder,
    private val sendEvents: SendEventsUseCase,
    @param:ApplicationScope private val scope: CoroutineScope,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : TrackEventUseCase {

    /** The recorder is entered on the caller's thread, so events keep the order of the calls; nothing waits to send. */
    override suspend fun invoke(event: AnalyticsEvent): AppResult<Unit> {
        val queued = recorder.record(event.name, event.properties)
        if (queued is AppResult.Success && queued.value >= SEND_THRESHOLD) {
            scope.launch(ioDispatcher) { sendEvents(SendTrigger.QUEUE_FULL) }
        }
        return queued.map { }
    }
}
