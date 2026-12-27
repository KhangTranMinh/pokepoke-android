package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components

import androidx.compose.runtime.snapshotFlow
import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.analytics.api.AnalyticsEvent
import com.khangtm.pokepoke.feature.analytics.api.TrackEventUseCase

/**
 * `screen_viewed` of an embedded page, under the names it reports (backend `docs/api.md` §15.3): anything not in
 * [screens] is dropped. A page reports its screen again when its Activity is recreated, so it is recorded only when it
 * changes.
 */
internal class PageScreenViews(
    private val trackEvent: TrackEventUseCase,
    private val navigator: Navigator,
    private val key: NavKey,
    private val screens: Set<String>,
) {
    private var viewed: String? = null

    /** Back from a screen above, the page is a new one to the user. Runs for as long as the page does. */
    suspend fun forgetWhenCovered() {
        snapshotFlow { navigator.backStack.lastOrNull() }.collect { top ->
            if (top != key) viewed = null
        }
    }

    suspend fun record(screen: String) {
        if (screen !in screens || screen == viewed) return
        viewed = screen
        trackEvent(AnalyticsEvent("screen_viewed", mapOf("screen" to screen)))
    }
}
