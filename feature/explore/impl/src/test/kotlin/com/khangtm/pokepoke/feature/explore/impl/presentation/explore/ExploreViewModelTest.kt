package com.khangtm.pokepoke.feature.explore.impl.presentation.explore

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.explore.impl.FakeFlags
import com.khangtm.pokepoke.feature.explore.impl.FakeQuizKey
import com.khangtm.pokepoke.feature.explore.impl.domain.usecase.ObserveExploreCardsUseCaseImpl
import com.khangtm.pokepoke.feature.explore.impl.quizCard
import com.khangtm.pokepoke.feature.explore.impl.rewardsCard
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ExploreViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val flags = FakeFlags(AppFeature.QUIZ)
    private val auth = FakeAuthSession()

    private fun viewModel(navigator: Navigator = FakeNavigator(listOf(ExploreNavKey))) = ExploreViewModel(
        ObserveExploreCardsUseCaseImpl(setOf(quizCard, rewardsCard), flags.observe),
        auth.observeAuthState,
        navigator,
    )

    private fun ExploreViewModel.ids() = uiState.value.cards?.map { it.id }

    @Test
    fun `starts loading, then shows the cards of the flags that are on`() = runTest(main.testDispatcher) {
        val viewModel = viewModel()
        assertEquals(null, viewModel.ids())

        testScheduler.advanceUntilIdle()
        assertEquals(listOf("quiz"), viewModel.ids())

        flags.enabled.value = setOf(AppFeature.QUIZ, AppFeature.REWARDS)
        testScheduler.advanceUntilIdle()
        assertEquals(listOf("quiz", "rewards"), viewModel.ids())

        flags.enabled.value = emptySet()
        testScheduler.advanceUntilIdle()
        assertEquals(emptyList<String>(), viewModel.ids())
    }

    @Test
    fun `the sign in line shows only while signed out`() = runTest(main.testDispatcher) {
        val viewModel = viewModel()
        testScheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.showsLoginHint)

        auth.state.value = AppResult.Success(AuthState.LoggedIn(Session("1", "a@b.c", "Ash", 0)))
        testScheduler.advanceUntilIdle()
        assertFalse(viewModel.uiState.value.showsLoginHint)

        auth.state.value = AppResult.Failure(AppError.Unknown())
        testScheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.showsLoginHint)
    }

    @Test
    fun `tapping a card pushes its target, signed out too`() = runTest(main.testDispatcher) {
        val navigator = FakeNavigator(listOf(ExploreNavKey))
        val viewModel = viewModel(navigator)
        testScheduler.advanceUntilIdle()

        viewModel.onAction(ExploreUiAction.CardClicked("quiz"))

        assertEquals(listOf<NavRequest>(NavRequest.Push(FakeQuizKey)), navigator.requests)
    }

    @Test
    fun `a second tap while the screen is opening does nothing, and a later one works again`() =
        runTest(main.testDispatcher) {
            val navigator = SlowNavigator(ExploreNavKey)
            val viewModel = viewModel(navigator)
            testScheduler.advanceUntilIdle()

            viewModel.onAction(ExploreUiAction.CardClicked("quiz"))
            testScheduler.advanceUntilIdle()
            viewModel.onAction(ExploreUiAction.CardClicked("quiz"))
            assertEquals(1, navigator.requests.size)

            // The screen opens, then the user comes back.
            navigator.stack.add(FakeQuizKey)
            Snapshot.sendApplyNotifications()
            testScheduler.advanceUntilIdle()
            viewModel.onAction(ExploreUiAction.CardClicked("quiz"))
            assertEquals("not from under another screen", 1, navigator.requests.size)
            navigator.stack.removeAt(1)
            viewModel.onAction(ExploreUiAction.CardClicked("quiz"))
            assertEquals(2, navigator.requests.size)
        }

    @Test
    fun `a card that is no longer shown does nothing`() = runTest(main.testDispatcher) {
        val navigator = FakeNavigator(listOf(ExploreNavKey))
        val viewModel = viewModel(navigator)
        testScheduler.advanceUntilIdle()

        viewModel.onAction(ExploreUiAction.CardClicked("rewards"))

        assertTrue(navigator.requests.isEmpty())
    }

    /** Like the real navigator while its interceptors run: the stack has not moved yet. */
    private class SlowNavigator(root: NavKey) : Navigator {
        val stack = mutableStateListOf(root)
        val requests = mutableListOf<NavRequest>()
        override val backStack: List<NavKey> get() = stack
        override fun execute(request: NavRequest) {
            requests += request
        }

        override fun goBack(): Boolean = false
    }
}
