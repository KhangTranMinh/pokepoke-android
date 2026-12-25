package com.khangtm.pokepoke.feature.analytics.impl.domain

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.analytics.impl.domain.usecase.AnalyticsFixture
import com.khangtm.pokepoke.feature.analytics.impl.domain.usecase.EVENT_SCREEN_VIEWED
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UsageRecorderTest {

    private val fixture = AnalyticsFixture()
    private val recorder = fixture.recorder
    private val queue = fixture.events.queue

    private suspend fun screen(name: String = "home") = recorder.record(EVENT_SCREEN_VIEWED, mapOf("screen" to name))

    private fun minutes(count: Int) = count * 60_000L

    @Test
    fun `a session opens with app_opened, once, and seq counts up from 1`() = runTest {
        recorder.start()
        screen()
        recorder.start()
        screen("favourite")

        assertEquals(listOf("app_opened", "screen_viewed", "screen_viewed"), fixture.names)
        assertEquals(listOf(1, 2, 3), queue.map { it.seq })
        assertEquals(1, queue.map { it.sessionId }.distinct().size)
        assertEquals(3, queue.map { it.id }.distinct().size)
    }

    @Test
    fun `an event before the start still comes after app_opened`() = runTest {
        screen()

        assertEquals(listOf("app_opened", "screen_viewed"), fixture.names)
    }

    @Test
    fun `record returns the size of the queue`() = runTest {
        val result = screen()

        assertEquals(AppResult.Success(2), result)
    }

    @Test
    fun `30 minutes in the background start a new session, seq again from 1`() = runTest {
        recorder.start()
        val first = fixture.session.id()

        recorder.enterBackground()
        fixture.now += minutes(30)
        recorder.enterForeground()

        assertNotEquals(first, fixture.session.id())
        assertEquals(listOf("app_opened", "app_opened"), fixture.names)
        assertEquals(listOf(1, 1), queue.map { it.seq })
    }

    @Test
    fun `less than 30 minutes keep the session, also added up over two visits`() = runTest {
        recorder.start()
        val first = fixture.session.id()

        repeat(2) {
            recorder.enterBackground()
            fixture.now += minutes(29)
            recorder.enterForeground()
        }
        screen()

        assertEquals(first, fixture.session.id())
        assertEquals(listOf(1, 2), queue.map { it.seq })
    }

    @Test
    fun `an event that arrives before the foreground signal belongs to the new session`() = runTest {
        recorder.start()
        recorder.enterBackground()
        fixture.now += minutes(31)

        recorder.record("push_opened", mapOf("topic" to "random-pokemon-dev"))
        recorder.enterForeground()

        assertEquals(listOf("app_opened", "app_opened", "push_opened"), fixture.names)
        assertEquals(listOf(1, 1, 2), queue.map { it.seq })
    }

    @Test
    fun `logout starts a new session without a user`() = runTest {
        fixture.signIn("a")
        screen()
        val first = fixture.session.id()

        fixture.signOut()
        AnalyticsSessionCleaner(recorder).clear()

        val last = queue.last()
        assertEquals("app_opened", last.name)
        assertEquals(1, last.seq)
        assertNotEquals(first, last.sessionId)
        assertNull(last.userId)
        assertEquals("a", queue.first().userId)
    }

    @Test
    fun `a flag never loaded or unreadable still queues`() = runTest {
        fixture.flag.value = AppResult.Success(null)
        screen()
        fixture.flag.value = AppResult.Failure(AppError.Unknown())
        screen()

        assertEquals(3, queue.size)
    }

    @Test
    fun `flag off records nothing`() = runTest {
        fixture.flag.value = AppResult.Success(false)

        assertEquals(AppResult.Success(0), screen())
        assertTrue(queue.isEmpty())
    }

    @Test
    fun `sharing off clears the queue and records nothing, on again opens a new session`() = runTest {
        screen()
        val first = fixture.session.id()

        recorder.setSharing(false)
        screen()
        assertTrue(queue.isEmpty())

        recorder.setSharing(true)
        assertNotEquals(first, fixture.session.id())
        assertEquals(listOf("app_opened"), fixture.names)
        assertEquals(1, queue.single().seq)
    }

    @Test
    fun `turning sharing on when it is on changes nothing`() = runTest {
        screen()
        val first = fixture.session.id()

        recorder.setSharing(true)

        assertEquals(first, fixture.session.id())
        assertEquals(2, queue.size)
    }

    @Test
    fun `the queue holds 500 events, the oldest go first`() = runTest {
        repeat(505) { screen() }

        assertEquals(500, queue.size)
        assertEquals(7, queue.first().seq)
        assertEquals(506, queue.last().seq)
    }
}
