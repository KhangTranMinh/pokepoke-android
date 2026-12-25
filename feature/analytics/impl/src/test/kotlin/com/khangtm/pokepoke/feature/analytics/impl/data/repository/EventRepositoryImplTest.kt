package com.khangtm.pokepoke.feature.analytics.impl.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.core.network.createTestApiServiceFactory
import com.khangtm.pokepoke.feature.analytics.impl.data.local.AnalyticsDatabase
import com.khangtm.pokepoke.feature.analytics.impl.data.remote.EventApi
import com.khangtm.pokepoke.feature.analytics.impl.domain.model.QueuedEvent
import java.time.Instant
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EventRepositoryImplTest {

    private val server = MockWebServer()
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val database = Room.inMemoryDatabaseBuilder(context, AnalyticsDatabase::class.java).build()
    private lateinit var repository: EventRepositoryImpl

    @Before
    fun setUp() {
        server.start()
        repository = EventRepositoryImpl(
            database.queuedEventDao(),
            createTestApiServiceFactory(server.url("/").toString()).create<EventApi>(),
            Json { explicitNulls = false },
            HttpErrorCodeParser { body -> Regex("\"code\":\"(\\w+)\"").find(body)?.groupValues?.get(1) },
        )
    }

    @After
    fun tearDown() {
        server.close()
        database.close()
    }

    private fun event(number: Int, properties: Map<String, String> = emptyMap(), userId: String? = null) = QueuedEvent(
        id = "00000000-0000-0000-0000-%012d".format(number),
        name = "screen_viewed",
        sessionId = "c1a5f0c2-6a52-4c39-9a7a-4f1d2b8e7f33",
        seq = number,
        occurredAtMillis = 1_798_444_800_120L,
        properties = properties,
        userId = userId,
    )

    private fun <T> DataResult<T>.value(): T = (this as DataResult.Success).value

    private fun answer(code: Int, body: String = "") =
        server.enqueue(MockResponse.Builder().code(code).addHeader("Content-Type", "application/json").body(body).build())

    @Test
    fun `events come back oldest first, with everything they had`() = runTest {
        val first = event(2, mapOf("screen" to "details", "pokemonId" to "25"), userId = "a")
        val second = event(1)
        repository.add(first, 500)
        repository.add(second, 500)

        assertEquals(listOf(first, second), repository.pending().value())
    }

    @Test
    fun `above the capacity the oldest are dropped`() = runTest {
        var size = 0
        (1..502).forEach { size = repository.add(event(it), 500).value() }

        assertEquals(500, size)
        val queued = repository.pending().value()
        assertEquals(3, queued.first().seq)
        assertEquals(502, queued.last().seq)
    }

    @Test
    fun `delete removes the given events, clear removes all`() = runTest {
        (1..3).forEach { repository.add(event(it), 500) }

        repository.delete(listOf(event(2).id))
        assertEquals(listOf(1, 3), repository.pending().value().map { it.seq })

        repository.clear()
        assertTrue(repository.pending().value().isEmpty())
    }

    @Test
    fun `a batch is at most 30 events`() = runTest {
        val batch = repository.firstBatch((1..45).map { event(it) }).value()

        assertEquals((1..30).toList(), batch.map { it.seq })
    }

    @Test
    fun `a batch is at most 16 KB of body`() = runTest {
        val big = (1..30).map { event(it, mapOf("screen" to "x".repeat(2_000))) }

        val batch = repository.firstBatch(big).value()
        answer(200)
        repository.send(batch, authorized = true)

        val bytes = server.takeRequest().body?.size ?: 0
        assertTrue("$bytes", bytes <= MAX_BODY_BYTES)
        assertTrue("$bytes", bytes + 2_100 > MAX_BODY_BYTES)
    }

    @Test
    fun `the request has the shape of the contract`() = runTest {
        answer(200, """{"accepted":2,"duplicates":0,"rejected":[]}""")

        val result = repository.send(listOf(event(1, mapOf("screen" to "details", "pokemonId" to "25")), event(2)), true)

        assertEquals(DataResult.Success(Unit), result)
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/v1/events", request.url.encodedPath)
        assertNull(request.headers["X-Skip-Auth"])
        val events = Json.parseToJsonElement(request.body!!.utf8()).jsonObject.getValue("events").jsonArray
        val first = events[0].jsonObject
        assertEquals("screen_viewed", first.getValue("name").jsonPrimitive.content)
        assertEquals(1, first.getValue("seq").jsonPrimitive.int)
        assertEquals("2026-12-28T08:00:00.120Z", first.getValue("occurredAt").jsonPrimitive.content)
        val properties = first.getValue("properties").jsonObject
        assertEquals(false, properties.getValue("pokemonId").jsonPrimitive.isString)
        assertEquals("details", properties.getValue("screen").jsonPrimitive.content)
        assertTrue("userId never leaves the device", "userId" !in first)
        assertTrue(events[1].jsonObject.getValue("properties").jsonObject.isEmpty())
    }

    @Test
    fun `sends the request example of api md and takes both example answers as sent`() = runTest {
        val session = "c1a5f0c2-6a52-4c39-9a7a-4f1d2b8e7f33"
        val events = listOf(
            QueuedEvent(
                "7d0b6c1e-2f7e-4a0b-8a53-0c5b1f3f9a10", "app_opened", session, 1,
                Instant.parse("2026-12-28T08:00:00.120Z").toEpochMilli(), emptyMap(), null,
            ),
            QueuedEvent(
                "0e9f4b57-9a0c-4b39-b0f7-6d2f7d1c5e21", "screen_viewed", session, 2,
                Instant.parse("2026-12-28T08:00:00.480Z").toEpochMilli(), mapOf("screen" to "home"), "a",
            ),
        )

        listOf("backend_events_response.json", "backend_events_response_rejected.json").forEach { answerFile ->
            answer(200, example(answerFile))

            assertEquals(DataResult.Success(Unit), repository.send(events, authorized = true))

            val sent = server.takeRequest().body!!.utf8()
            assertEquals(Json.parseToJsonElement(example("backend_events_request.json")), Json.parseToJsonElement(sent))
        }
    }

    private fun example(name: String) = requireNotNull(javaClass.classLoader?.getResource(name)).readText()

    @Test
    fun `without Bearer the request asks the auth interceptor to stay away`() = runTest {
        answer(200)

        repository.send(listOf(event(1)), authorized = false)

        assertEquals("true", server.takeRequest().headers["X-Skip-Auth"])
    }

    @Test
    fun `an error carries the status and the code`() = runTest {
        answer(403, """{"error":{"code":"feature_disabled"}}""")

        val result = repository.send(listOf(event(1)), authorized = true)

        assertEquals(DataResult.Failure(DataError.Network.Http(403, "feature_disabled")), result)
    }
}
