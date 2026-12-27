package com.khangtm.pokepoke.feature.appearance.impl.presentation.sync

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.appearance.api.RefreshAppearanceUseCase
import com.khangtm.pokepoke.feature.appearance.impl.domain.usecase.ReloadAppearanceUseCase
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.payment.api.ObservePlanChangesUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppearanceSyncViewModelTest {

    private val auth = FakeAuthSession()
    private val flag = MutableStateFlow(true)
    private val planChanges = MutableStateFlow(0)
    private var refreshes = 0
    private var reloads = 0

    @Before
    fun setMain() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun resetMain() = Dispatchers.resetMain()

    private fun signIn(userId: String) {
        auth.state.value = AppResult.Success(AuthState.LoggedIn(Session(userId, "a@b.c", "Ash", 0)))
    }

    private fun signOut() {
        auth.state.value = AppResult.Success(AuthState.LoggedOut)
    }

    private fun viewModel() = AppearanceSyncViewModel(
        observeAuthState = auth.observeAuthState,
        observeFeatureEnabled = ObserveFeatureEnabledUseCase { flag.map { AppResult.Success(it) } },
        observePlanChanges = ObservePlanChangesUseCase { planChanges.map { AppResult.Success(it) } },
        refreshAppearance = RefreshAppearanceUseCase { AppResult.Success(Unit).also { refreshes++ } },
        reloadAppearance = ReloadAppearanceUseCase { AppResult.Success(Unit).also { reloads++ } },
    )

    @Test
    fun `asked once when the app opens signed in, and each time it comes back`() {
        signIn("u1")
        val viewModel = viewModel()
        assertEquals(0, refreshes)

        viewModel.onForeground()
        assertEquals(1, refreshes)

        viewModel.onForeground()
        assertEquals(2, refreshes)
    }

    @Test
    fun `asked after a sign-in, and not while signed out or with the flag off`() {
        signOut()
        flag.value = false
        val viewModel = viewModel()
        viewModel.onForeground()

        signIn("u1")
        assertEquals(0, refreshes)

        flag.value = true
        assertEquals(1, refreshes)

        signOut()
        viewModel.onForeground()
        assertEquals(1, refreshes)

        signIn("u2")
        assertEquals(2, refreshes)
    }

    @Test
    fun `a changed plan reloads, the count that was there at the start does not`() {
        signIn("u1")
        planChanges.value = 3
        viewModel().onForeground()
        assertEquals(0, reloads)

        planChanges.value = 4
        assertEquals(1, reloads)

        signOut()
        planChanges.value = 5
        assertEquals(1, reloads)
    }
}
