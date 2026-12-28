package com.khangtm.pokepoke.di.core

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import dagger.hilt.android.ActivityRetainedLifecycle
import dagger.hilt.android.lifecycle.RetainedLifecycle
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

private data class TestKey(val id: Int) : NavKey

class NavigatorModuleTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private class FakeLifecycle : ActivityRetainedLifecycle {
        private val listeners = mutableListOf<RetainedLifecycle.OnClearedListener>()

        override fun addOnClearedListener(listener: RetainedLifecycle.OnClearedListener) {
            listeners += listener
        }

        override fun removeOnClearedListener(listener: RetainedLifecycle.OnClearedListener) {
            listeners -= listener
        }

        fun clear() = listeners.toList().forEach { it.onCleared() }
    }

    @Test
    fun `the provided navigator works on Main and stops when the retained component is cleared`() {
        val lifecycle = FakeLifecycle()
        val navigator = NavigatorModule.provideNavigator(emptySet(), lifecycle)

        navigator.execute(NavRequest.Push(TestKey(1)))
        mainRule.testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(listOf<NavKey>(TestKey(1)), navigator.backStack)

        lifecycle.clear()
        navigator.execute(NavRequest.Push(TestKey(2)))
        mainRule.testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("scope cancelled: no more requests are processed", listOf<NavKey>(TestKey(1)), navigator.backStack)
    }
}
