package com.khangtm.pokepoke.feature.featureflag.impl.trigger

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.featureflag.api.RefreshFeaturesUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.usecase.RefreshStaleFeaturesUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Assert.assertEquals
import org.junit.Test


@OptIn(ExperimentalCoroutinesApi::class)
class FeatureFlagStarterImplTest {

    private val dispatcher = StandardTestDispatcher()
    private val scope = TestScope(dispatcher)
    private val auth = FakeAuthSession()
    private var loads = 0
    private var staleChecks = 0
    private val owner = object : LifecycleOwner {
        val registry = LifecycleRegistry.createUnsafe(this)
        override val lifecycle: Lifecycle get() = registry
    }

    private fun start() {
        FeatureFlagStarterImpl(
            owner.lifecycle,
            auth.observeAuthState,
            RefreshFeaturesUseCase { loads++; AppResult.Success(Unit) },
            RefreshStaleFeaturesUseCase { staleChecks++; AppResult.Success(Unit) },
            scope,
            dispatcher,
        ).start()
        scope.advanceUntilIdle()
    }

    private fun signIn(displayName: String = "Ash") {
        auth.state.value = AppResult.Success(AuthState.LoggedIn(Session("u1", "a@b.c", displayName, 1L)))
        scope.advanceUntilIdle()
    }

    @Test
    fun `loads at start`() {
        start()

        assertEquals(1, loads)
    }

    @Test
    fun `loads again right after sign in and sign out, not when the same user changes`() {
        start()

        signIn()
        assertEquals(2, loads)
        signIn(displayName = "Ash 2")
        assertEquals(2, loads)
        auth.state.value = AppResult.Success(AuthState.LoggedOut)
        scope.advanceUntilIdle()
        assertEquals(3, loads)
    }

    @Test
    fun `coming to the foreground only loads a stale copy`() {
        start()

        owner.registry.currentState = Lifecycle.State.RESUMED
        scope.advanceUntilIdle()

        assertEquals(1, staleChecks)
        assertEquals(1, loads)
    }
}
