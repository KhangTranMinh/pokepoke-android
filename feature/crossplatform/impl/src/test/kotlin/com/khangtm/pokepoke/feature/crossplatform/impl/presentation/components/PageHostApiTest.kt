package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components

import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.core.network.createTestApiServiceFactory
import com.khangtm.pokepoke.feature.crossplatform.impl.data.repository.HostRequestRepositoryImpl
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.SendHostRequestUseCaseImpl
import com.khangtm.pokepoke.rewards.HostNetworkException
import com.khangtm.pokepoke.rewards.HostResponse
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.Call
import okhttp3.Interceptor
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** The page's `HostApi` down to the wire: the real use case, repository, Retrofit and OkHttp on a `MockWebServer`. */
class PageHostApiTest {

    private val server = MockWebServer()
    private val calls = CopyOnWriteArrayList<Call>()
    private lateinit var hostApi: PageHostApi

    @Before
    fun start() {
        server.start()
        val spy = Interceptor { chain ->
            calls += chain.call()
            chain.proceed(chain.request())
        }
        val factory = createTestApiServiceFactory(server.url("/").toString(), setOf(spy))
        hostApi = PageHostApi(
            SendHostRequestUseCaseImpl(HostRequestRepositoryImpl(factory.create(), HttpErrorCodeParser.None)),
        )
    }

    @After
    fun stop() = server.close()

    private fun send(method: String, path: String, body: String? = null): HostResponse =
        runBlocking { hostApi.send(method, path, body) }

    private fun enqueue(code: Int, body: String = "") =
        server.enqueue(MockResponse.Builder().code(code).body(body).build())

    @Test
    fun `an answer is passed on with its status and body`() {
        enqueue(200, """{"items":[]}""")

        assertEquals(HostResponse(200, """{"items":[]}"""), send("GET", "v1/rewards"))
        assertEquals("GET /v1/rewards HTTP/1.1", server.takeRequest().requestLine)
    }

    @Test
    fun `HTTP errors are normal answers`() {
        listOf(400, 401, 403, 404, 409, 426, 429, 500, 502, 503).forEach { code ->
            enqueue(code, """{"error":{"code":"c$code"}}""")

            assertEquals(HostResponse(code, """{"error":{"code":"c$code"}}"""), send("GET", "v1/me/cart"))
        }
    }

    @Test
    fun `the checkout body and the whole error body of the server arrive unchanged`() {
        val order = """{"checkoutId":"5b7f3c0e-0d0a-4d0e-8a53-7a1d2c33b7c1","items":[{"rewardId":7,"finalPrice":475}]}"""
        val refusal = sample("backend_checkout_refused.json")
        enqueue(409, refusal)

        val answer = send("POST", "v1/me/checkout", order)

        assertEquals(HostResponse(409, refusal), answer)
        assertEquals(order, server.takeRequest().body?.utf8())
    }

    @Test
    fun `an answer without a body has a null body`() {
        enqueue(204)

        val response = send("DELETE", "v1/me/cart/items/7")

        assertEquals(204, response.status)
        assertNull(response.body)
        assertEquals("DELETE", server.takeRequest().method)
    }

    @Test
    fun `the body goes as JSON, and POST or PUT without one send an empty body`() {
        enqueue(200, "{}")
        enqueue(200, "{}")

        send("POST", "v1/me/checkout", """{"checkoutId":"a"}""")
        send("PUT", "v1/me/cart/items/7")

        val checkout = server.takeRequest()
        assertEquals("""{"checkoutId":"a"}""", checkout.body?.utf8())
        assertTrue(checkout.headers["Content-Type"].orEmpty().startsWith("application/json"))
        val add = server.takeRequest()
        assertEquals("PUT /v1/me/cart/items/7 HTTP/1.1", add.requestLine)
        assertEquals("", add.body?.utf8().orEmpty())
    }

    @Test
    fun `a path outside the list throws before any network call`() {
        listOf("v1/me/sessions", "v1/rewards/../me", "v1%2Frewards", "https://evil.example/v1/rewards").forEach {
            assertThrows(IllegalArgumentException::class.java) { send("GET", it) }
        }
        assertEquals(0, server.requestCount)
        assertTrue(calls.isEmpty())
    }

    @Test
    fun `no network throws HostNetworkException`() {
        server.close()

        assertThrows(HostNetworkException::class.java) { send("GET", "v1/rewards") }
    }

    @Test
    fun `cancelling stays a CancellationException and cancels the HTTP call`() = runBlocking {
        server.enqueue(MockResponse.Builder().headersDelay(30, TimeUnit.SECONDS).body("{}").build())
        val request = async(Dispatchers.IO) { hostApi.send("GET", "v1/rewards", null) }
        assertNotNull(server.takeRequest(10, TimeUnit.SECONDS))

        request.cancel()
        val thrown = runCatching { withTimeout(5_000) { request.await() } }.exceptionOrNull()

        assertTrue("$thrown", thrown is CancellationException && thrown !is kotlinx.coroutines.TimeoutCancellationException)
        assertTrue(calls.single().isCanceled())
    }
}
