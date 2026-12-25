package com.khangtm.pokepoke.feature.analytics.impl.trigger

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.analytics.api.AnalyticsStarter
import com.khangtm.pokepoke.feature.analytics.impl.domain.UsageRecorder
import com.khangtm.pokepoke.feature.analytics.impl.domain.usecase.SendEventsUseCase
import com.khangtm.pokepoke.feature.analytics.impl.domain.usecase.SendTrigger
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureStateUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

internal const val SEND_INTERVAL_MILLIS = 30_000L

/**
 * Opens the first usage session, sends every 30 seconds in the foreground and once more on `ON_STOP`, and empties the
 * queue when the flag turns off.
 *
 * The send of `ON_STOP` is a plain coroutine on [scope] (no WorkManager): the process is still alive for a few seconds
 * after the app leaves the screen, and what does not get through stays in the queue.
 */
internal class AnalyticsStarterImpl(
    private val lifecycle: Lifecycle,
    private val recorder: UsageRecorder,
    private val sendEvents: SendEventsUseCase,
    private val observeFeatureState: ObserveFeatureStateUseCase,
    private val scope: CoroutineScope,
    private val ioDispatcher: CoroutineDispatcher,
) : AnalyticsStarter {

    private var timer: Job? = null

    override fun start() {
        scope.launch(ioDispatcher) { recorder.start() }
        scope.launch(ioDispatcher) {
            observeFeatureState(AppFeature.EVENT_TRACKING)
                .distinctUntilChanged()
                .collect { if ((it as? AppResult.Success)?.value == false) recorder.clearQueue() }
        }
        lifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_START -> onForeground()
                    Lifecycle.Event.ON_STOP -> onBackground()
                    else -> Unit
                }
            },
        )
    }

    private fun onForeground() {
        // Undispatched: takes its place in the recorder before the screens that appear next.
        scope.launch(ioDispatcher, start = CoroutineStart.UNDISPATCHED) { recorder.enterForeground() }
        timer?.cancel()
        timer = scope.launch(ioDispatcher) {
            while (true) {
                delay(SEND_INTERVAL_MILLIS)
                // Its own coroutine: going to the background stops the timer, not a send that is on its way.
                send()
            }
        }
    }

    private fun onBackground() {
        recorder.enterBackground()
        timer?.cancel()
        send()
    }

    private fun send() {
        scope.launch(ioDispatcher) { sendEvents(SendTrigger.SCHEDULED) }
    }
}
