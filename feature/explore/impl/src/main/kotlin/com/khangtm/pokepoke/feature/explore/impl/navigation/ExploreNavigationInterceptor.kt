package com.khangtm.pokepoke.feature.explore.impl.navigation

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.InterceptResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.NavigationInterceptor
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.explore.impl.domain.usecase.ObserveExploreCardsUseCase
import com.khangtm.pokepoke.feature.featureflag.api.ReportFeaturePausedUseCase
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * A request that ends on Explore while the tab is hidden (the `explore` deeplink) goes to Home with the "paused" notice.
 * Only the last key counts: a screen opened above Explore is judged by its own flag (featureflag interceptor).
 */
internal class ExploreNavigationInterceptor @Inject constructor(
    private val observeExploreCards: ObserveExploreCardsUseCase,
    private val reportFeaturePaused: ReportFeaturePausedUseCase,
) : NavigationInterceptor {

    override val priority: Int = PRIORITY

    override suspend fun intercept(request: NavRequest, currentStack: List<NavKey>): InterceptResult {
        val target = when (request) {
            is NavRequest.Push -> request.key
            is NavRequest.ReplaceTop -> request.key
            is NavRequest.ResetTo -> request.keys.lastOrNull()
        }
        if (target != ExploreNavKey) return InterceptResult.Proceed
        val cards = (observeExploreCards().first() as? AppResult.Success)?.value
        if (!cards.isNullOrEmpty()) return InterceptResult.Proceed
        reportFeaturePaused()
        return InterceptResult.Redirect(NavRequest.ResetTo(listOf(HomeNavKey)))
    }

    internal companion object {
        /** After onboarding (0) and auth (100). */
        const val PRIORITY = 160
    }
}
