package com.khangtm.pokepoke.feature.analytics.impl.presentation.tracking

import androidx.compose.runtime.snapshots.Snapshot
import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.FakeNavigator
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.analytics.impl.domain.usecase.TrackScreenUseCase
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ScreenTrackingViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private data object Home : NavKey
    private data object Favourite : NavKey
    private data class Details(val id: Int) : NavKey

    private val tracked = mutableListOf<NavKey>()
    private val navigator = FakeNavigator(initialStack = listOf(Home))

    private fun TestScope.start() {
        ScreenTrackingViewModel(TrackScreenUseCase { tracked += it; AppResult.Success(Unit) }, navigator)
        settle()
    }

    private fun TestScope.settle() {
        Snapshot.sendApplyNotifications()
        advanceUntilIdle()
    }

    private fun TestScope.go(request: NavRequest) {
        navigator.execute(request)
        settle()
    }

    @Test
    fun `records the first screen, each new one and the one gone back to`() = runTest {
        start()
        go(NavRequest.Push(Details(25)))
        navigator.goBack()
        settle()
        go(NavRequest.ResetTo(listOf(Favourite)))

        assertEquals(listOf(Home, Details(25), Home, Favourite), tracked)
    }

    @Test
    fun `the same stack again adds nothing, the same key on top of itself does`() = runTest {
        start()
        go(NavRequest.ResetTo(listOf(Home)))
        settle()
        assertEquals(listOf<NavKey>(Home), tracked)

        go(NavRequest.Push(Home))
        assertEquals(listOf<NavKey>(Home, Home), tracked)
    }

    @Test
    fun `an empty stack records nothing`() = runTest {
        navigator.execute(NavRequest.ResetTo(emptyList()))
        start()

        assertEquals(emptyList<NavKey>(), tracked)
    }
}
