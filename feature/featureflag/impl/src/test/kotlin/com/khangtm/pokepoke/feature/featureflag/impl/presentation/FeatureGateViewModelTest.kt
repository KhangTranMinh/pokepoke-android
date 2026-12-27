package com.khangtm.pokepoke.feature.featureflag.impl.presentation

import androidx.compose.runtime.snapshots.Snapshot
import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.FeatureGated
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.featureflag.api.ReportFeaturePausedUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase.ConsumeFeaturePausedUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase.ObserveFeaturePausedUseCase
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.ui.common.UiText
import com.khangtm.pokepoke.ui.translation.R
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test


private data object QuizKey : NavKey, FeatureGated {
    override val feature = AppFeature.QUIZ
}

@OptIn(ExperimentalCoroutinesApi::class)
class FeatureGateViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val quizOn = MutableStateFlow(true)
    private val rewardsOn = MutableStateFlow(true)
    private val pending = MutableStateFlow(false)

    private fun viewModel(navigator: FakeNavigator) = FeatureGateViewModel(
        ObserveFeatureEnabledUseCase { feature ->
            (if (feature == AppFeature.REWARDS) rewardsOn else quizOn).map { AppResult.Success(it) }
        },
        ObserveFeaturePausedUseCase { pending.map { AppResult.Success(it) } },
        ReportFeaturePausedUseCase { pending.value = true; AppResult.Success(Unit) },
        ConsumeFeaturePausedUseCase { pending.value = false; AppResult.Success(Unit) },
        navigator,
    )

    /** What the UI does on a device: tell snapshot readers about the writes to the back stack. */
    private fun TestScope.settle() {
        Snapshot.sendApplyNotifications()
        advanceUntilIdle()
    }

    @Test
    fun `leaves the screen with a notice when its flag turns off`() = runTest(main.testDispatcher) {
        val navigator = FakeNavigator(listOf(HomeNavKey, QuizKey))
        val viewModel = viewModel(navigator)
        settle()
        assertEquals(listOf(HomeNavKey, QuizKey), navigator.backStack)
        assertNull(viewModel.uiState.value.message)

        quizOn.value = false
        settle()

        assertEquals(listOf<NavKey>(HomeNavKey), navigator.backStack)
        assertEquals(1, navigator.backCount)
        assertEquals(UiText.Res(R.string.featureflag_paused), viewModel.uiState.value.message?.text)

        viewModel.onAction(FeatureGateUiAction.MessageShown)
        settle()
        assertNull(viewModel.uiState.value.message)
    }

    @Test
    fun `leaves a screen that is opened, or returned to, while its flag is off`() = runTest(main.testDispatcher) {
        quizOn.value = false
        val navigator = FakeNavigator(listOf(HomeNavKey))
        viewModel(navigator)
        settle()
        assertEquals(0, navigator.backCount)

        navigator.execute(NavRequest.Push(QuizKey))
        settle()

        assertEquals(listOf<NavKey>(HomeNavKey), navigator.backStack)
    }

    @Test
    fun `a gated screen with nothing under it goes to Home`() = runTest(main.testDispatcher) {
        val navigator = FakeNavigator(listOf(QuizKey))
        viewModel(navigator)
        settle()

        quizOn.value = false
        settle()

        assertEquals(listOf<NavKey>(HomeNavKey), navigator.backStack)
    }

    @Test
    fun `a screen that either of two flags keeps open is left only when both are off`() = runTest(main.testDispatcher) {
        val either = object : NavKey, FeatureGated {
            override val feature = AppFeature.QUIZ
            override val alternativeFeatures = setOf(AppFeature.REWARDS)
        }
        val navigator = FakeNavigator(listOf(HomeNavKey, either))
        viewModel(navigator)
        settle()

        quizOn.value = false
        settle()
        assertEquals(0, navigator.backCount)

        rewardsOn.value = false
        settle()
        assertEquals(listOf<NavKey>(HomeNavKey), navigator.backStack)
    }

    @Test
    fun `a screen under the top one is left alone`() = runTest(main.testDispatcher) {
        val navigator = FakeNavigator(listOf(HomeNavKey, QuizKey, HomeNavKey))
        viewModel(navigator)
        quizOn.value = false
        settle()

        assertEquals(0, navigator.backCount)
    }
}
