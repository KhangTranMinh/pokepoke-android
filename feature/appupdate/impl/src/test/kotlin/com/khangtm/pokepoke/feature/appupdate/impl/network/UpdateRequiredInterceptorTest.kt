package com.khangtm.pokepoke.feature.appupdate.impl.network

import com.khangtm.pokepoke.feature.appupdate.impl.data.local.AppUpdateMemory
import com.khangtm.pokepoke.feature.appupdate.impl.domain.model.UpdateRejection
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class UpdateRequiredInterceptorTest {

    private val server = MockWebServer()
    private val memory = AppUpdateMemory()
    private val client = OkHttpClient.Builder().addInterceptor(UpdateRequiredInterceptor(memory)).build()

    @Before
    fun setUp() = server.start()

    @After
    fun tearDown() = server.close()

    /** The body as the caller of the request reads it. */
    private fun call(code: Int, body: String): String {
        server.enqueue(MockResponse.Builder().code(code).body(body).build())
        return client.newCall(Request.Builder().url(server.url("/v1/pokemon")).build()).execute().use { response ->
            assertEquals(code, response.code)
            response.body.string()
        }
    }

    @Test
    fun `426 update_required is noted and the response goes on unchanged, without a retry`() {
        val body = """{"error":{"code":"update_required","message":"m","requestId":"r","minVersion":"2.0.0","updateUrl":"https://x"}}"""

        assertEquals(body, call(426, body))

        assertEquals(UpdateRejection("2.0.0", "https://x"), memory.rejection.value)
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `updateUrl may be absent`() {
        call(426, """{"error":{"code":"update_required","minVersion":"2.0.0"}}""")

        assertEquals(UpdateRejection("2.0.0", null), memory.rejection.value)
    }

    @Test
    fun `other responses gate nothing`() {
        call(200, """{"error":{"code":"update_required"}}""")
        call(400, """{"error":{"code":"update_required"}}""")
        call(426, """{"error":{"code":"something_else"}}""")
        call(426, "Upgrade Required")
        call(426, "")

        assertNull(memory.rejection.value)
    }
}
