package com.khangtm.pokepoke.network

import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class InAppMessagePendingInterceptorTest {

    private val server = MockWebServer()
    private var announced = 0
    private val client = OkHttpClient.Builder().addInterceptor(InAppMessagePendingInterceptor { announced++ }).build()

    @Before
    fun start() = server.start()

    @After
    fun stop() = server.close()

    private fun call(code: Int, header: String?): Pair<Int, String> {
        val response = MockResponse.Builder().code(code).body("body")
        if (header != null) response.addHeader("X-InApp-Pending", header)
        server.enqueue(response.build())
        return client.newCall(Request.Builder().url(server.url("/v1/me")).build()).execute()
            .use { it.code to it.body.string() }
    }

    @Test
    fun `the header is noted whatever the status, and the response passes untouched`() {
        assertEquals(200 to "body", call(200, "1"))
        assertEquals(402 to "body", call(402, "1"))
        assertEquals(200 to "body", call(200, null))
        assertEquals(200 to "body", call(200, "0"))

        assertEquals(2, announced)
    }
}
