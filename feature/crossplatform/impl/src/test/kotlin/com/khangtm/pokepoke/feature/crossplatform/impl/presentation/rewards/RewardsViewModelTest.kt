package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.rewards

import androidx.compose.runtime.snapshots.Snapshot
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
import com.khangtm.pokepoke.feature.credit.api.CreditNavKey
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.credit.api.UpdateCreditBalanceUseCase
import com.khangtm.pokepoke.feature.crossplatform.api.RewardsNavKey
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.HostPage
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.HostRequestOutcome
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.SendHostRequestUseCase
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.ui.common.UiText
import com.khangtm.pokepoke.ui.translation.R
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class RewardsViewModelTest {

    /** Unconfined: what the ViewModel launches is done when the call returns. */
    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule
    val mainDispatcher = MainDispatcherRule(UnconfinedTestDispatcher())

    private val key = RewardsNavKey()
    private val auth = FakeAuthSession()
    private val themeId = MutableStateFlow<String?>(null)
    private val topupFlag = MutableStateFlow(false)
    private val navigator = FakeNavigator(listOf(ExploreNavKey, key))
    private val balances = mutableListOf<Int>()
    private val events = mutableListOf<AnalyticsEvent>()
    private var refreshes = 0

    private fun loggedIn(userId: String) =
        AppResult.Success(AuthState.LoggedIn(Session(userId, "a@b.c", "Ash", 0)))

    private fun viewModel(navKey: RewardsNavKey = key): RewardsViewModel {
        auth.state.value = loggedIn("u1")
        return RewardsViewModel(
            sendHostRequest = object : SendHostRequestUseCase {
                override suspend fun invoke(page: HostPage, method: String, path: String, body: String?) =
                    AppResult.Success(HostRequestOutcome.Refused)
            },
            observeAuthState = auth.observeAuthState,
            observeThemeId = ObserveThemeIdUseCase { themeId.map { AppResult.Success(it) } },
            updateCreditBalance = UpdateCreditBalanceUseCase { balances += it; AppResult.Success(Unit) },
            refreshCredit = RefreshCreditUseCase { refreshes++; AppResult.Success(Unit) },
            trackEvent = TrackEventUseCase { events += it; AppResult.Success(Unit) },
            observeFeatureEnabled = { topupFlag.map { AppResult.Success(it) } },
            navigator = navigator,
            key = navKey,
        )
    }

    /** Tells `snapshotFlow` that the back stack changed, as a frame does in the app. */
    private fun frame() = Snapshot.sendApplyNotifications()

    private val loginRequest = NavRequest.ReplaceTop(LoginNavKey(pending = NavRequest.Push(key)))

    private fun screens() = events.map { it.properties.getValue("screen") }

    @Test
    fun `the page opens on the screen of the key`() {
        assertEquals("rewards", viewModel().uiState.value.startPath)
        assertEquals("rewards/cart", viewModel(RewardsNavKey(RewardsNavKey.START_CART)).uiState.value.startPath)
    }

    @Test
    fun `close goes back once, a second tap does not pop the screen below`() {
        val viewModel = viewModel()

        viewModel.onAction(RewardsUiAction.Close)
        viewModel.onAction(RewardsUiAction.Close)

        assertEquals(listOf<NavKey>(ExploreNavKey), navigator.backStack)
        assertEquals(1, navigator.backCount)
    }

    @Test
    fun `top up has no screen yet, so it only says so, once`() {
        val viewModel = viewModel()

        viewModel.onAction(RewardsUiAction.OpenTopup)

        assertEquals(listOf(ExploreNavKey, key), navigator.backStack)
        assertEquals(emptyList<NavRequest>(), navigator.requests)
        assertEquals(UiText.Res(R.string.rewards_topup_unavailable), viewModel.uiState.value.message?.text)

        viewModel.onAction(RewardsUiAction.MessageShown)

        assertNull(viewModel.uiState.value.message)
    }

    @Test
    fun `the top-up button opens the Shop while its flag is on`() {
        topupFlag.value = true
        val viewModel = viewModel()

        viewModel.onAction(RewardsUiAction.OpenTopup)

        assertEquals(listOf<NavRequest>(NavRequest.Push(CreditNavKey)), navigator.requests)
        assertNull(viewModel.uiState.value.message)
    }

    @Test
    fun `a new balance of the page is saved`() {
        viewModel().onAction(RewardsUiAction.CreditChanged(45))

        assertEquals(listOf(45), balances)
    }

    @Test
    fun `a balance that arrives after the session changed is dropped`() {
        val viewModel = viewModel()

        auth.state.value = loggedIn("u2")
        viewModel.onAction(RewardsUiAction.CreditChanged(45))

        assertEquals(emptyList<Int>(), balances)
    }

    @Test
    fun `only known screen names are recorded, once until the screen changes`() {
        val viewModel = viewModel()

        listOf("rewards", "rewards", "a@b.c", "", "Rewards", "home", "cart", "rewards")
            .forEach { viewModel.onAction(RewardsUiAction.ScreenViewed(it)) }

        assertEquals(listOf("rewards", "cart", "rewards"), screens())
        assertEquals(setOf("screen_viewed"), events.map { it.name }.toSet())
    }

    @Test
    fun `back from a screen above, the screen of the page is recorded again`() {
        val viewModel = viewModel()
        viewModel.onAction(RewardsUiAction.ScreenViewed("rewards"))

        navigator.execute(NavRequest.Push(HomeNavKey))
        frame()
        navigator.goBack()
        frame()
        viewModel.onAction(RewardsUiAction.ScreenViewed("rewards"))

        assertEquals(listOf("rewards", "rewards"), screens())
    }

    @Test
    fun `losing the session replaces the page with Login, which comes back to it`() {
        viewModel()

        auth.state.value = AppResult.Success(AuthState.LoggedOut)
        frame()

        assertEquals(listOf<NavRequest>(loginRequest), navigator.requests)
    }

    @Test
    fun `another user closes the page too, the same user with new data does not`() {
        viewModel()

        auth.state.value = AppResult.Success(AuthState.LoggedIn(Session("u1", "new@b.c", "Red", 0)))
        frame()
        assertEquals(emptyList<NavRequest>(), navigator.requests)

        auth.state.value = loggedIn("u2")
        frame()

        assertEquals(listOf<NavRequest>(loginRequest), navigator.requests)
    }

    @Test
    fun `losing the session under another screen closes the page when it is back on top`() {
        viewModel()
        navigator.execute(NavRequest.Push(HomeNavKey))
        frame()

        auth.state.value = AppResult.Success(AuthState.LoggedOut)
        frame()
        assertEquals(listOf<NavRequest>(NavRequest.Push(HomeNavKey)), navigator.requests)

        navigator.goBack()
        frame()

        assertEquals(listOf(NavRequest.Push(HomeNavKey), loginRequest), navigator.requests)
    }

    @Test
    fun `the balance is loaded again once the page is closed, not while it is covered`() {
        viewModel()
        navigator.execute(NavRequest.Push(HomeNavKey))
        frame()
        navigator.goBack()
        frame()
        assertEquals(0, refreshes)

        // As system back does: the ViewModel is not told.
        navigator.goBack()
        frame()

        assertEquals(1, refreshes)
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
