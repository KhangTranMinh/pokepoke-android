package com.khangtm.pokepoke.di.core

import kotlin.coroutines.ContinuationInterceptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CommonModuleTest {

    @Test
    fun `provides the real IO dispatcher and an application scope on Default`() {
        assertSame(Dispatchers.IO, CommonModule.provideIoDispatcher())
        assertSame(Dispatchers.Default, CommonModule.provideApplicationScope().coroutineContext[ContinuationInterceptor])
    }

    @Test
    fun `application scope uses the given dispatcher and survives a failing child`() {
        val dispatcher = StandardTestDispatcher()
        val scope = CommonModule.applicationScope(dispatcher)
        assertEquals(dispatcher, scope.coroutineContext[ContinuationInterceptor])

        var secondRan = false
        val failing = scope.async<Unit> { throw IllegalStateException("child fails") }
        scope.launch { secondRan = true }
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(failing.isCancelled)
        assertTrue(scope.isActive)
        assertTrue(secondRan)
    }
}
