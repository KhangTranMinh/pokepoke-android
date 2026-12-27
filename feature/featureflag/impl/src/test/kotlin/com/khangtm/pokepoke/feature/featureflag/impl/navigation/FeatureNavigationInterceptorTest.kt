package com.khangtm.pokepoke.feature.featureflag.impl.navigation

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.InterceptResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.FeatureGated
import com.khangtm.pokepoke.feature.featureflag.api.ReportFeaturePausedUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase.CheckFeatureAccessUseCase
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test


private data object QuizKey : NavKey, FeatureGated {
    override val feature = AppFeature.QUIZ
}

private data object EitherKey : NavKey, FeatureGated {
    override val feature = AppFeature.QUIZ
    override val alternativeFeatures = setOf(AppFeature.REWARDS)
}

class FeatureNavigationInterceptorTest {

    private var enabled = false
    private val checked = mutableListOf<Set<Set<AppFeature>>>()
    private var notices = 0
    private val interceptor = FeatureNavigationInterceptor(
        CheckFeatureAccessUseCase { checked += it; AppResult.Success(enabled) },
        ReportFeaturePausedUseCase { notices++; AppResult.Success(Unit) },
    )

    private val toHome = InterceptResult.Redirect(NavRequest.ResetTo(listOf(HomeNavKey)))

    @Test
    fun `runs after onboarding and auth`() {
        assertEquals(150, interceptor.priority)
    }

    @Test
    fun `keys without a flag are not checked, so existing destinations stay as they are`() = runTest {
        assertEquals(InterceptResult.Proceed, interceptor.intercept(NavRequest.Push(HomeNavKey), emptyList()))

        assertEquals(emptyList<Set<Set<AppFeature>>>(), checked)
        assertEquals(0, notices)
    }

    @Test
    fun `a gated key with its flag on proceeds`() = runTest {
        enabled = true

        assertEquals(InterceptResult.Proceed, interceptor.intercept(NavRequest.Push(QuizKey), emptyList()))
        assertEquals(listOf(setOf(setOf(AppFeature.QUIZ))), checked)
        assertEquals(0, notices)
    }

    @Test
    fun `a gated key with its flag off goes to Home with a notice, for every kind of request`() = runTest {
        listOf(
            NavRequest.Push(QuizKey),
            NavRequest.ReplaceTop(QuizKey),
            NavRequest.ResetTo(listOf(HomeNavKey, QuizKey)),
        ).forEach { assertEquals(toHome, interceptor.intercept(it, emptyList())) }

        assertEquals(3, notices)
    }

    @Test
    fun `a key with another flag that keeps it open is asked about as one gate`() = runTest {
        enabled = true

        interceptor.intercept(NavRequest.Push(EitherKey), emptyList())

        assertEquals(listOf(setOf(setOf(AppFeature.QUIZ, AppFeature.REWARDS))), checked)
    }
}
