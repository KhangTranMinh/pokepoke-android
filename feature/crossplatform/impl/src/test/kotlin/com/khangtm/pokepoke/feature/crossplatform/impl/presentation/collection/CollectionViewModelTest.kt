package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection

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
import com.khangtm.pokepoke.feature.crossplatform.api.CollectionNavKey
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.HostPage
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.HostRequestOutcome
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.SendHostRequestUseCase
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class CollectionViewModelTest {

    /** Unconfined: what the ViewModel launches is done when the call returns. */
    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule
    val mainDispatcher = MainDispatcherRule(UnconfinedTestDispatcher())

    private val auth = FakeAuthSession()
    private val themeId = MutableStateFlow<String?>(null)
    private val navigator = FakeNavigator(listOf(ExploreNavKey, CollectionNavKey))
    private val events = mutableListOf<AnalyticsEvent>()
    private val asked = mutableListOf<HostPage>()

    private fun loggedIn(userId: String) =
        AppResult.Success(AuthState.LoggedIn(Session(userId, "a@b.c", "Ash", 0)))

    private fun viewModel(): CollectionViewModel {
        auth.state.value = loggedIn("u1")
        return CollectionViewModel(
            sendHostRequest = object : SendHostRequestUseCase {
                override suspend fun invoke(page: HostPage, method: String, path: String, body: String?) =
                    AppResult.Success(HostRequestOutcome.Answered(200, "{}")).also { asked += page }
            },
            observeAuthState = auth.observeAuthState,
            observeThemeId = ObserveThemeIdUseCase { themeId.map { AppResult.Success(it) } },
            trackEvent = TrackEventUseCase { events += it; AppResult.Success(Unit) },
            navigator = navigator,
        )
    }

    private fun frame() = Snapshot.sendApplyNotifications()

    private val loginRequest = NavRequest.ReplaceTop(LoginNavKey(pending = NavRequest.Push(CollectionNavKey)))

    @Test
    fun `requests of the page are those of the collection`() {
        runBlocking { viewModel().hostApi.send("GET", "v1/me/rewards", null) }

        assertEquals(listOf(HostPage.COLLECTION), asked)
    }

    @Test
    fun `close goes back once, a second tap does not pop the screen below`() {
        val viewModel = viewModel()

        viewModel.onAction(CollectionUiAction.Close)
        viewModel.onAction(CollectionUiAction.Close)

        assertEquals(listOf<NavKey>(ExploreNavKey), navigator.backStack)
        assertEquals(1, navigator.backCount)
    }

    @Test
    fun `only the collection screen is recorded, once until it was covered`() {
        val viewModel = viewModel()

        listOf("collection", "collection", "rewards", "")
            .forEach { viewModel.onAction(CollectionUiAction.ScreenViewed(it)) }
        assertEquals(1, events.size)

        navigator.execute(NavRequest.Push(HomeNavKey))
        frame()
        navigator.goBack()
        frame()
        viewModel.onAction(CollectionUiAction.ScreenViewed("collection"))

        assertEquals(listOf("collection", "collection"), events.map { it.properties.getValue("screen") })
    }

    @Test
    fun `losing the session replaces the page with Login, which comes back to it`() {
        viewModel()

        auth.state.value = AppResult.Success(AuthState.LoggedOut)
        frame()

        assertEquals(listOf<NavRequest>(loginRequest), navigator.requests)
    }

    @Test
    fun `another user closes the page once it is on top again`() {
        viewModel()
        navigator.execute(NavRequest.Push(HomeNavKey))
        frame()
        auth.state.value = loggedIn("u2")
        frame()
        assertEquals(listOf<NavRequest>(NavRequest.Push(HomeNavKey)), navigator.requests)

        navigator.goBack()
        frame()

        assertEquals(listOf(NavRequest.Push(HomeNavKey), loginRequest), navigator.requests)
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
