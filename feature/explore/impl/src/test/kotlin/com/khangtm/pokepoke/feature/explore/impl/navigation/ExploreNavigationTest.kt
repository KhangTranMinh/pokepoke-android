package com.khangtm.pokepoke.feature.explore.impl.navigation

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.deeplink.DeepLink
import com.khangtm.pokepoke.core.navigation.InterceptResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.explore.impl.FakeFlags
import com.khangtm.pokepoke.feature.explore.impl.FakeQuizKey
import com.khangtm.pokepoke.feature.explore.impl.domain.usecase.ObserveExploreCardsUseCaseImpl
import com.khangtm.pokepoke.feature.explore.impl.quizCard
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ReportFeaturePausedUseCase
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExploreNavigationTest {

    private val flags = FakeFlags()
    private val cards = ObserveExploreCardsUseCaseImpl(setOf(quizCard), flags.observe)
    private var notices = 0
    private val interceptor =
        ExploreNavigationInterceptor(cards, ReportFeaturePausedUseCase { notices++; AppResult.Success(Unit) })

    private val openExplore = NavRequest.ResetTo(listOf(ExploreNavKey))

    @Test
    fun `explore opens the tab`() {
        assertEquals(openExplore, ExploreDeepLinkHandler.handle(DeepLink(listOf("explore"), emptyMap())))
        assertNull(ExploreDeepLinkHandler.handle(DeepLink(listOf("explore", "quiz"), emptyMap())))
    }

    @Test
    fun `while the tab is hidden the request goes to Home with the notice`() = runTest {
        val result = interceptor.intercept(openExplore, emptyList())

        assertEquals(InterceptResult.Redirect(NavRequest.ResetTo(listOf(HomeNavKey))), result)
        assertEquals(1, notices)
    }

    @Test
    fun `with a visible card the request goes through`() = runTest {
        flags.enabled.value = setOf(AppFeature.QUIZ)

        assertEquals(InterceptResult.Proceed, interceptor.intercept(openExplore, emptyList()))
        assertEquals(0, notices)
    }

    @Test
    fun `a screen above Explore and other requests are left alone`() = runTest {
        listOf(
            NavRequest.ResetTo(listOf(ExploreNavKey, FakeQuizKey)),
            NavRequest.ResetTo(listOf(HomeNavKey)),
            NavRequest.Push(FakeQuizKey),
            NavRequest.ReplaceTop(HomeNavKey),
        ).forEach { assertEquals(InterceptResult.Proceed, interceptor.intercept(it, emptyList())) }
        assertEquals(0, notices)
    }

    @Test
    fun `the tab is visible only with a visible card`() = runTest {
        val tab = ExploreTopLevelDestination(cards)

        assertEquals(1, tab.order)
        assertEquals(ExploreNavKey, tab.key)
        assertEquals(false, tab.isVisible.first())
        flags.enabled.value = setOf(AppFeature.QUIZ)
        assertEquals(true, tab.isVisible.first())
    }

    @Test
    fun `the screen is named explore`() {
        assertEquals(ScreenView("explore"), ExploreScreenNameMapper.map(ExploreNavKey))
        assertNull(ExploreScreenNameMapper.map(HomeNavKey))
    }
}
