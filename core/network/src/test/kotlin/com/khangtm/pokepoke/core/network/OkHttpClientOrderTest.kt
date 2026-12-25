package com.khangtm.pokepoke.core.network

import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class OkHttpClientOrderTest {

    private val server = MockWebServer()
    private val calls = mutableListOf<String>()

    @Before
    fun start() = server.start()

    @After
    fun stop() = server.close()

    private fun recording(name: String) = Interceptor { chain ->
        calls += name
        chain.proceed(chain.request())
    }

    private fun get(client: okhttp3.OkHttpClient): String =
        client.newCall(Request.Builder().url(server.url("/v1/features")).build()).execute().use { it.body.string() }

    @Test
    fun `mocks run after the app interceptors and the observers`() {
        val mock = Interceptor { chain ->
            calls += "mock:" + chain.request().header("X-Added")
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(200).message("OK")
                .body("mocked".toResponseBody()).build()
        }
        val header = Interceptor { chain ->
            calls += "app"
            chain.proceed(chain.request().newBuilder().header("X-Added", "yes").build())
        }

        val body = get(createOkHttpClient(setOf(header), setOf(recording("observer")), setOf(mock)))

        assertEquals("mocked", body)
        assertEquals(listOf("app", "observer", "mock:yes"), calls)
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `no mocks sends the request to the server`() {
        server.enqueue(MockResponse.Builder().body("real").build())

        assertEquals("real", get(createOkHttpClient(setOf(recording("app")), mocks = emptySet())))
        assertEquals(1, server.requestCount)
    }
}
