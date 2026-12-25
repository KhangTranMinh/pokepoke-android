package com.khangtm.pokepoke.feature.analytics.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.feature.analytics.impl.domain.userId
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SendEventsUseCaseTest {

    private val fixture = AnalyticsFixture()
    private val recorder = fixture.recorder
    private val events = fixture.events
    private val send = fixture.sendUseCase()

    private suspend fun screen() = recorder.record(EVENT_SCREEN_VIEWED, mapOf("screen" to "home"))

    private suspend fun scheduled() = send(SendTrigger.SCHEDULED)

    /** Per request: the users of its events, and whether it carried the Bearer. */
    private fun sent() = events.sends.map { (batch, authorized) -> batch.map { it.userId }.distinct() to authorized }

    @Test
    fun `signed out, everything goes without Bearer`() = runTest {
        screen()

        scheduled()

        assertEquals(listOf(listOf<String?>(null) to false), sent())
        assertTrue(events.queue.isEmpty())
    }

    @Test
    fun `events of this session before the login go with the Bearer of who signed in`() = runTest {
        screen()
        fixture.signIn("a")
        screen()

        scheduled()

        assertEquals(listOf(listOf(null, "a") to true), sent())
    }

    @Test
    fun `events of another user never carry the Bearer of the current one`() = runTest {
        fixture.signIn("a")
        screen()
        fixture.signOut()
        recorder.startNewSession()
        fixture.signIn("b")
        screen()

        scheduled()

        // a: app_opened + screen; then the unowned app_opened of the session after logout, with b's screen.
        assertEquals(listOf(listOf<String?>("a") to false, listOf(null, "b") to true), sent())
        assertTrue(events.queue.isEmpty())
    }

    @Test
    fun `unowned events of an older session go without Bearer`() = runTest {
        screen()
        recorder.startNewSession()
        val oldSession = events.queue.first().sessionId
        fixture.signIn("a")

        scheduled()

        assertEquals(listOf(false, true), events.sends.map { it.second })
        assertEquals(listOf(oldSession), events.sends[0].first.map { it.sessionId }.distinct())
    }

    @Test
    fun `at most 30 events per request, until the queue is empty`() = runTest {
        repeat(69) { screen() }

        scheduled()

        assertEquals(listOf(30, 30, 10), events.sends.map { it.first.size })
        assertTrue(events.queue.isEmpty())
    }

    @Test
    fun `offline keeps the events and sends them when the network is back`() = runTest {
        screen()
        events.sendError = DataError.Network.NoConnection

        val result = scheduled()
        assertTrue(result is AppResult.Failure)
        assertEquals(2, events.queue.size)

        events.sendError = null
        scheduled()
        assertTrue(events.queue.isEmpty())
        assertEquals(events.sends[0].first, events.sends[1].first)
    }

    @Test
    fun `401, 429, 5xx, 404 and timeouts keep the events`() = runTest {
        screen()
        val errors = listOf(
            DataError.Network.Http(401, "unauthorized"),
            DataError.Network.Http(429, "rate_limited"),
            DataError.Network.Http(500),
            DataError.Network.Http(403, "other"),
            DataError.Network.Http(426, "update_required"),
            DataError.Network.Timeout,
            DataError.NotFound,
        )

        errors.forEach { error ->
            events.sendError = error
            scheduled()
            assertEquals("$error", 2, events.queue.size)
        }
        assertEquals(errors.size, events.sends.size)
    }

    @Test
    fun `400 and 413 delete the events of the request and go on`() = runTest {
        for (code in listOf(400, 413)) {
            repeat(31) { screen() }
            events.sends.clear()
            events.sendError = DataError.Network.Http(code, "invalid_body")

            scheduled()

            assertTrue("$code", events.queue.isEmpty())
            assertTrue("$code", events.sends.size >= 2)
        }
    }

    @Test
    fun `403 feature_disabled clears the queue`() = runTest {
        repeat(40) { screen() }
        events.sendError = DataError.Network.Http(403, "feature_disabled")

        scheduled()

        assertEquals(1, events.sends.size)
        assertTrue(events.queue.isEmpty())
    }

    @Test
    fun `flags never loaded queue but do not send, flag off clears`() = runTest {
        fixture.flag.value = AppResult.Success(null)
        screen()

        scheduled()
        assertTrue(events.sends.isEmpty())
        assertEquals(2, events.queue.size)

        fixture.flag.value = AppResult.Success(false)
        scheduled()
        assertTrue(events.sends.isEmpty())
        assertTrue(events.queue.isEmpty())
    }

    @Test
    fun `sharing off sends nothing`() = runTest {
        screen()
        fixture.sharing.enabled.value = false

        scheduled()

        assertTrue(events.sends.isEmpty())
    }

    @Test
    fun `one send at a time`() = runTest {
        screen()
        val gate = CompletableDeferred<Unit>()
        events.gate = gate

        launch { scheduled() }
        launch { scheduled() }
        runCurrent()
        assertEquals(1, events.sends.size)
        launch { send(SendTrigger.QUEUE_FULL) }
        runCurrent()
        assertEquals(1, events.sends.size)

        gate.complete(Unit)
        runCurrent()
        // The second one found the queue empty.
        assertEquals(1, events.sends.size)
    }

    @Test
    fun `after a failure a full queue does not retry, the timer does`() = runTest {
        screen()
        events.sendError = DataError.Network.NoConnection
        scheduled()

        repeat(5) { send(SendTrigger.QUEUE_FULL) }
        assertEquals(1, events.sends.size)

        events.sendError = null
        scheduled()
        assertEquals(2, events.sends.size)
        screen()
        send(SendTrigger.QUEUE_FULL)
        assertEquals(3, events.sends.size)
    }

    @Test
    fun `a delete that fails stops instead of sending the same events again`() = runTest {
        screen()
        events.deleteError = DataError.Local.Write(IllegalStateException("disk"))

        val result = scheduled()

        assertTrue(result is AppResult.Failure)
        assertEquals(1, events.sends.size)
    }
}
