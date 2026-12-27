package com.khangtm.pokepoke.feature.inappmessage.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.core.network.createTestApiServiceFactory
import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessageAction
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessageTemplate
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class InAppMessageRepositoryImplTest {

    private val server = MockWebServer()
    private val stores = FakeKeyValueStoreFactory()
    private var signedIn: String? = "u1"

    @Before
    fun start() = server.start()

    @After
    fun stop() = server.close()

    private fun repository() = InAppMessageRepositoryImpl(
        stores,
        createTestApiServiceFactory(server.url("/").toString(), emptySet()).create(),
        HttpErrorCodeParser.None,
    )

    private fun enqueue(code: Int, body: String = "") =
        server.enqueue(MockResponse.Builder().code(code).addHeader("Content-Type", "application/json").body(body).build())

    private suspend fun InAppMessageRepositoryImpl.send(userId: String = "u1") = flush(userId) { signedIn }

    private fun sent(): Pair<String, String> {
        val request = server.takeRequest()
        return request.url.encodedPath to request.body!!.utf8()
    }

    private fun item(id: String, template: String = "popup", expiresAt: String = "2030-01-01T00:00:00Z") =
        """{"id":"$id","category":"promotion","template":"$template","title":"T","body":"B","imageUrl":null,
            "buttonText":"Go","link":"quiz","expiresAt":"$expiresAt"}"""

    @Test
    fun `messages keep the order, unknown templates and broken ones are left out`() = runBlocking {
        enqueue(
            200,
            """{"items":[${item("a", "banner")},${item("b", "fullscreen")},${item("c", expiresAt = "soon")},
                {"id":"d"},${item("e")}]}""",
        )

        val messages = (repository().getMessages() as DataResult.Success).value

        assertEquals(listOf("a", "e"), messages.map { it.id })
        assertEquals(InAppMessageTemplate.BANNER, messages.first().template)
        assertEquals("quiz", messages.first().link)
    }

    @Test
    fun `what cannot be sent survives a restart and is sent in order`() = runBlocking {
        val first = repository()
        first.record("u1", "a", InAppMessageAction.SHOWN)
        first.record("u1", "a", InAppMessageAction.CLICKED)
        first.record("u1", "a", InAppMessageAction.CLICKED)
        enqueue(500)

        assertTrue(first.send() is DataResult.Failure)
        assertEquals("/v1/me/inapp-messages/a/actions" to """{"action":"shown"}""", sent())

        val reopened = repository()
        assertEquals(DataResult.Success(setOf("a")), reopened.getShownIds("u1"))
        enqueue(204)
        enqueue(204)
        assertEquals(DataResult.Success(Unit), reopened.send())

        assertEquals("""{"action":"shown"}""", sent().second)
        assertEquals("""{"action":"clicked"}""", sent().second)
        // Nothing left: no third request.
        reopened.send()
        assertEquals(3, server.requestCount)
    }

    @Test
    fun `an entry the server refuses for good is dropped, the next one still goes`() = runBlocking {
        val repository = repository()
        listOf("gone", "bad", "ok").forEach { repository.record("u1", it, InAppMessageAction.DISMISSED) }
        enqueue(404)
        enqueue(400)
        enqueue(204)

        assertEquals(DataResult.Success(Unit), repository.send())
        repository.send()

        assertEquals(3, server.requestCount)
    }

    @Test
    fun `the queue of one user is never sent as another`() = runBlocking {
        val repository = repository()
        repository.record("u1", "a", InAppMessageAction.SHOWN)

        signedIn = "u2"
        repository.send("u1")
        repository.send("u2")

        assertEquals(0, server.requestCount)
        assertEquals(DataResult.Success(emptySet<String>()), repository.getShownIds("u2"))
        signedIn = "u1"
        enqueue(204)
        repository.send()
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `a refusal that arrives after the user changed keeps the entry`() = runBlocking {
        val repository = repository()
        repository.record("u1", "a", InAppMessageAction.SHOWN)
        enqueue(404)
        var asked = 0

        // Signed in before the request, somebody else by the time of the answer.
        repository.flush("u1") { if (asked++ == 0) "u1" else "u2" }
        enqueue(204)
        repository.send()

        assertEquals(2, server.requestCount)
    }

    @Test
    fun `a server error is reported as such`() = runBlocking {
        enqueue(503)

        val result = repository().getMessages() as DataResult.Failure

        assertEquals(503, (result.error as DataError.Network.Http).code)
        assertNull((result.error as DataError.Network.Http).errorCode)
    }
}
