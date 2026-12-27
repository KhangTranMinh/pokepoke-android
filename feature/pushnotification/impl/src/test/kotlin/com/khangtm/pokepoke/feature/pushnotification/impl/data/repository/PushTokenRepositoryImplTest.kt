package com.khangtm.pokepoke.feature.pushnotification.impl.data.repository

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.core.network.createTestApiServiceFactory
import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.model.PushRegistration
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PushTokenRepositoryImplTest {

    private val server = MockWebServer()
    private val stores = FakeKeyValueStoreFactory()
    private var signedIn: String? = "u1"

    @Before
    fun start() = server.start()

    @After
    fun stop() = server.close()

    private fun repository() = PushTokenRepositoryImpl(
        stores,
        createTestApiServiceFactory(server.url("/").toString(), emptySet()).create(),
        HttpErrorCodeParser.None,
    )

    private fun enqueue(code: Int = 204, delayMillis: Long = 0) = server.enqueue(
        MockResponse.Builder().code(code).headersDelay(delayMillis, TimeUnit.MILLISECONDS).build(),
    )

    private suspend fun PushTokenRepositoryImpl.send(
        userId: String = "u1",
        token: String = "token-1",
        afterSignIn: Boolean = false,
    ) = register(PushRegistration(userId, "inst-1", token), afterSignIn) { signedIn }

    private fun sent(): String {
        val request = checkNotNull(server.takeRequest(5, TimeUnit.SECONDS))
        return "${request.method} ${request.url.encodedPath} ${request.body?.utf8().orEmpty()}".trim()
    }

    private val put = """PUT /v1/me/devices/inst-1/push-token {"token":"token-1"}"""

    @Test
    fun `sends the token once per user and token, also across restarts`() = runBlocking {
        enqueue()
        assertEquals(DataResult.Success(Unit), repository().send())
        repository().send()

        assertEquals(put, sent())
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `a new token or another user is sent`() = runBlocking {
        repeat(3) { enqueue() }
        val repository = repository()
        repository.send()
        repository.send(token = "token-2")
        signedIn = "u2"
        repository.send(userId = "u2", token = "token-2")

        assertEquals(3, server.requestCount)
    }

    @Test
    fun `after a sign-in the same token of the same user is sent again`() = runBlocking {
        repeat(2) { enqueue() }
        val repository = repository()
        repository.send()
        repository.send(afterSignIn = true)

        assertEquals(2, server.requestCount)
    }

    @Test
    fun `a failure is sent again at the next trigger`() = runBlocking {
        enqueue(500)
        enqueue()
        val repository = repository()

        assertTrue(repository.send() is DataResult.Failure)
        assertEquals(DataResult.Success(Unit), repository.send())
        assertEquals(2, server.requestCount)
    }

    @Test
    fun `a failed second sign-in does not leave the old note`() = runBlocking {
        enqueue()
        enqueue(500)
        enqueue()
        val repository = repository()
        repository.send()
        repository.send(afterSignIn = true)
        repository.send()

        assertEquals(3, server.requestCount)
    }

    @Test
    fun `nothing is sent for a user who is not signed in any more`() = runBlocking {
        signedIn = null
        repository().send()
        signedIn = "u2"
        repository().send()

        assertEquals(0, server.requestCount)
    }

    @Test
    fun `the token is not stored as it is`() = runBlocking {
        enqueue()
        repository().send()

        val saved = stores.create("push_token").observeAll().first().values.joinToString()
        assertTrue(saved, "token-1" !in saved)
    }

    @Test
    fun `removing waits for a registration on its way, and none follows`() = runBlocking {
        enqueue(delayMillis = 300)
        enqueue()
        val repository = repository()
        val registering = async(Dispatchers.IO) { repository.send() }
        assertEquals(put, sent())

        assertEquals(DataResult.Success(Unit), repository.unregister("inst-1"))
        assertEquals("DELETE /v1/me/devices/inst-1/push-token", sent())
        registering.await()
        repository.send(token = "token-2")
        assertEquals(2, server.requestCount)
    }

    @Test
    fun `a registration that hangs is given up for the removal`() = runBlocking {
        enqueue(delayMillis = 30_000)
        enqueue()
        val repository = repository()
        val registering = async(Dispatchers.IO) { repository.send() }
        sent()

        assertEquals(DataResult.Success(Unit), repository.unregister("inst-1"))
        assertEquals("DELETE /v1/me/devices/inst-1/push-token", sent())
        assertEquals(DataResult.Success(Unit), registering.await())
    }

    @Test
    fun `forgetting makes no call, and the next registration is sent`() = runBlocking {
        enqueue()
        enqueue()
        val repository = repository()
        repository.send()

        repository.forget()
        assertEquals(1, server.requestCount)
        repository.send()
        assertEquals(2, server.requestCount)
    }
}
