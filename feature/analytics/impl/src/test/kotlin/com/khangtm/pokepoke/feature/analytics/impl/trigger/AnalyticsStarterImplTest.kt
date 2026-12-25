package com.khangtm.pokepoke.feature.analytics.impl.trigger

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.analytics.impl.domain.usecase.AnalyticsFixture
import com.khangtm.pokepoke.feature.analytics.impl.domain.usecase.EVENT_SCREEN_VIEWED
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AnalyticsStarterImplTest {

    private val dispatcher = StandardTestDispatcher()
    private val scope = TestScope(dispatcher)
    private val fixture = AnalyticsFixture()
    private val events = fixture.events
    private val owner = object : LifecycleOwner {
        val registry = LifecycleRegistry.createUnsafe(this)
        override val lifecycle: Lifecycle get() = registry
    }

    private fun start() {
        AnalyticsStarterImpl(owner.lifecycle, fixture.recorder, fixture.sendUseCase(), fixture.observeFlag, scope, dispatcher)
            .start()
        scope.runCurrent()
    }

    private fun move(state: Lifecycle.State) {
        owner.registry.currentState = state
        scope.runCurrent()
    }

    private fun screen() {
        scope.launch { fixture.recorder.record(EVENT_SCREEN_VIEWED, emptyMap()) }
        scope.runCurrent()
    }

    private fun pass(millis: Long) {
        scope.advanceTimeBy(millis)
        scope.runCurrent()
    }

    @After
    fun stop() {
        scope.cancel()
    }

    @Test
    fun `app start opens the session`() {
        start()

        assertEquals(listOf("app_opened"), fixture.names)
        assertTrue(events.sends.isEmpty())
    }

    @Test
    fun `sends every 30 seconds in the foreground`() {
        start()
        move(Lifecycle.State.RESUMED)

        pass(29_999)
        assertTrue(events.sends.isEmpty())
        pass(1)
        assertEquals(1, events.sends.size)

        screen()
        pass(30_000)
        assertEquals(2, events.sends.size)
    }

    @Test
    fun `going to the background sends at once and stops the timer`() {
        start()
        move(Lifecycle.State.RESUMED)

        move(Lifecycle.State.CREATED)
        assertEquals(1, events.sends.size)

        screen()
        pass(120_000)
        assertEquals(1, events.sends.size)
    }

    @Test
    fun `back after 30 minutes is a new session, rotation and a short visit add nothing`() {
        start()
        move(Lifecycle.State.RESUMED)
        move(Lifecycle.State.CREATED)
        fixture.now += 60_000
        move(Lifecycle.State.RESUMED)
        assertTrue(events.queue.isEmpty())

        move(Lifecycle.State.CREATED)
        fixture.now += NEW_SESSION
        move(Lifecycle.State.RESUMED)

        assertEquals(listOf("app_opened"), fixture.names)
        assertEquals(1, events.queue.single().seq)
    }

    @Test
    fun `the queue is emptied when the flag turns off`() {
        start()
        assertEquals(1, events.queue.size)

        fixture.flag.value = AppResult.Success(false)
        scope.runCurrent()

        assertTrue(events.queue.isEmpty())
    }

    private companion object {
        const val NEW_SESSION = 30 * 60_000L
    }
}
