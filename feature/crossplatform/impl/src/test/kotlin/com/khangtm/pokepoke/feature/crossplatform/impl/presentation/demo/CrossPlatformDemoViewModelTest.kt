package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.demo

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.analytics.api.AnalyticsEvent
import com.khangtm.pokepoke.feature.analytics.api.TrackEventUseCase
import com.khangtm.pokepoke.feature.appearance.api.ObserveThemeIdUseCase
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.credit.api.UpdateCreditBalanceUseCase
import com.khangtm.pokepoke.feature.crossplatform.api.CrossPlatformDemoNavKey
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.HostPage
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.HostRequestOutcome
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.SendHostRequestUseCase
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class CrossPlatformDemoViewModelTest {

    /** Unconfined: what the ViewModel launches is done when the call returns. */
    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule
    val mainDispatcher = MainDispatcherRule(UnconfinedTestDispatcher())

    private val auth = FakeAuthSession()
    private val themeId = MutableStateFlow<String?>(null)
    private val navigator = FakeNavigator(listOf(HomeNavKey, CrossPlatformDemoNavKey))
    private val balances = mutableListOf<Int>()
    private val events = mutableListOf<AnalyticsEvent>()

    private fun loggedIn(userId: String) =
        AppResult.Success(AuthState.LoggedIn(Session(userId, "a@b.c", "Ash", 0)))

    private fun viewModel(): CrossPlatformDemoViewModel {
        auth.state.value = loggedIn("u1")
        return CrossPlatformDemoViewModel(
            sendHostRequest = object : SendHostRequestUseCase {
                override suspend fun invoke(page: HostPage, method: String, path: String, body: String?) =
                    AppResult.Success(HostRequestOutcome.Refused)
            },
            observeAuthState = auth.observeAuthState,
            observeThemeId = ObserveThemeIdUseCase { themeId.map { AppResult.Success(it) } },
            updateCreditBalance = UpdateCreditBalanceUseCase { balances += it; AppResult.Success(Unit) },
            trackEvent = TrackEventUseCase { events += it; AppResult.Success(Unit) },
            navigator = navigator,
        )
    }

    private val loginRequest =
        NavRequest.ReplaceTop(LoginNavKey(pending = NavRequest.Push(CrossPlatformDemoNavKey)))

    @Test
    fun `the page starts on the reward shop with the default theme`() {
        assertEquals(CrossPlatformDemoUiState(startPath = "rewards", themeId = null), viewModel().uiState.value)
    }

    @Test
    fun `close goes back once, a second tap does not pop the screen below`() {
        val viewModel = viewModel()

        viewModel.onAction(CrossPlatformDemoUiAction.Close)
        viewModel.onAction(CrossPlatformDemoUiAction.Close)

        assertEquals(listOf<NavKey>(HomeNavKey), navigator.backStack)
        assertEquals(1, navigator.backCount)
    }

    @Test
    fun `top up does nothing yet`() {
        viewModel().onAction(CrossPlatformDemoUiAction.OpenTopup)

        assertEquals(listOf(HomeNavKey, CrossPlatformDemoNavKey), navigator.backStack)
        assertEquals(emptyList<NavRequest>(), navigator.requests)
    }

    @Test
    fun `a new balance is saved`() {
        viewModel().onAction(CrossPlatformDemoUiAction.CreditChanged(45))

        assertEquals(listOf(45), balances)
    }

    @Test
    fun `only known screen names are recorded, once until the screen changes`() {
        val viewModel = viewModel()

        listOf("rewards", "rewards", "a@b.c", "", "Rewards", "home", "cart", "rewards")
            .forEach { viewModel.onAction(CrossPlatformDemoUiAction.ScreenViewed(it)) }

        assertEquals(listOf("rewards", "cart", "rewards"), events.map { it.properties.getValue("screen") })
        assertEquals(setOf("screen_viewed"), events.map { it.name }.toSet())
    }

    @Test
    fun `losing the session replaces the page with Login, which comes back to it`() {
        viewModel()

        auth.state.value = AppResult.Success(AuthState.LoggedOut)

        assertEquals(listOf(loginRequest), navigator.requests)
    }

    @Test
    fun `another user closes the page too`() {
        viewModel()

        auth.state.value = loggedIn("u2")

        assertEquals(listOf(loginRequest), navigator.requests)
    }

    @Test
    fun `the same user with new data keeps the page`() {
        viewModel()

        auth.state.value = AppResult.Success(AuthState.LoggedIn(Session("u1", "new@b.c", "Red", 0)))

        assertEquals(emptyList<NavRequest>(), navigator.requests)
    }

    @Test
    fun `losing the session after the page was left changes nothing`() {
        viewModel()
        navigator.goBack()

        auth.state.value = AppResult.Success(AuthState.LoggedOut)

        assertEquals(emptyList<NavRequest>(), navigator.requests)
    }

    @Test
    fun `the page is told the theme of the user, and the default once it is gone`() {
        themeId.value = "water"
        val viewModel = viewModel()
        assertEquals("water", viewModel.uiState.value.themeId)

        themeId.value = null

        assertNull(viewModel.uiState.value.themeId)
    }
}
