package com.khangtm.pokepoke.feature.quiz.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLink
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.quiz.api.QuizNavKey
import org.junit.Assert.assertEquals
import org.junit.Test

class QuizNavigationTest {

    private fun handle(vararg segments: String) = QuizDeepLinkHandler.handle(DeepLink(segments.toList(), emptyMap()))

    @Test
    fun `the quiz deeplink opens it above Explore`() {
        assertEquals(NavRequest.ResetTo(listOf(ExploreNavKey, QuizNavKey)), handle("quiz"))
        assertEquals(null, handle("quiz", "101"))
        assertEquals(null, handle("explore"))
    }

    @Test
    fun `the card is the first one, behind the quiz flag`() {
        assertEquals("quiz", QuizExploreCard.id)
        assertEquals(100, QuizExploreCard.order)
        assertEquals(QuizNavKey, QuizExploreCard.target)
        assertEquals(AppFeature.QUIZ, QuizNavKey.feature)
    }

    @Test
    fun `the screen is named quiz`() {
        assertEquals(ScreenView("quiz"), QuizScreenNameMapper.map(QuizNavKey))
        assertEquals(null, QuizScreenNameMapper.map(ExploreNavKey))
    }
}
