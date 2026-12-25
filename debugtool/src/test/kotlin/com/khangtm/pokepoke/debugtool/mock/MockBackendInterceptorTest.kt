package com.khangtm.pokepoke.debugtool.mock

import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.debugtool.network.DebugNetworkInterceptor
import com.khangtm.pokepoke.debugtool.network.NetworkLogStore
import java.io.IOException
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MockBackendInterceptorTest {

    private val server = MockWebServer()
    private val factory = FakeKeyValueStoreFactory()
    private val settings = MockSettings(factory)
    private val log = NetworkLogStore()
    private val mock = MockBackendInterceptor(ApplicationProvider.getApplicationContext(), settings, delayMillis = 0)

    /** Like the app: the header and auth interceptors, then the network log, then the mock (innermost). */
    private val client = OkHttpClient.Builder()
        .addInterceptor(
            Interceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("X-App-Platform", "android")
                        .header("Authorization", "Bearer secret")
                        .build(),
                )
            },
        )
        .addInterceptor(DebugNetworkInterceptor(log))
        .addInterceptor(mock)
        .build()

    @Before
    fun start() = server.start()

    @After
    fun stop() = server.close()

    private fun call(path: String, post: Boolean = false): Pair<Response, String> {
        val request = Request.Builder().url(server.url(path))
        if (post) request.post("""{"events":[]}""".toRequestBody("application/json".toMediaType()))
        return client.newCall(request.build()).execute().use { it to it.body.string() }
    }

    private fun enable() = runBlocking { settings.setEnabled(true) }

    private fun pick(route: String, scenario: String) = runBlocking { settings.setScenario(route, scenario) }

    private fun assertGoesToTheServer(path: String, post: Boolean = false) {
        server.enqueue(MockResponse.Builder().body("real").build())

        val (response, body) = call(path, post)

        assertEquals("real", body)
        assertNull(response.header("X-Mock"))
    }

    @Test
    fun `is off by default so requests go to the network`() {
        assertGoesToTheServer("/v1/features")
        assertGoesToTheServer("/v1/events", post = true)
        assertEquals(2, server.requestCount)
    }

    @Test
    fun `goes back to the network once switched off again`() {
        enable()
        runBlocking { settings.setEnabled(false) }

        assertGoesToTheServer("/v1/features")
    }

    @Test
    fun `answers a mocked route without the network and marks the response`() {
        enable()

        val (response, body) = call("/v1/me/credit")

        assertEquals(200, response.code)
        assertEquals("1", response.header("X-Mock"))
        assertEquals(20, JSONObject(body).getInt("balance"))
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `is innermost so the network log sees headers, bearer and the mocked answer`() {
        enable()

        call("/v1/features")

        val entry = log.entries.value.single()
        val headers = entry.requestHeaders.toMap()
        assertEquals("android", headers["X-App-Platform"])
        assertEquals(DebugNetworkInterceptor.MASK, headers["Authorization"])
        assertTrue(entry.isMock)
        assertEquals(200, entry.responseCode)
        assertNotNull(entry.responseBody)
    }

    @Test
    fun `a real answer is not marked as mock in the log`() {
        assertGoesToTheServer("/v1/features")

        assertFalse(log.entries.value.single().isMock)
    }

    @Test
    fun `answers with the picked scenario and switches between scenarios`() {
        enable()

        pick("GET v1/me/credit", "zero")
        assertEquals(0, JSONObject(call("/v1/me/credit").second).getInt("balance"))

        pick("GET v1/me/credit", "server_error")
        val (response, body) = call("/v1/me/credit")
        assertEquals(500, response.code)
        assertEquals("internal_error", JSONObject(body).getJSONObject("error").getString("code"))

        pick("POST v1/events", "feature_disabled")
        assertEquals(403, call("/v1/events", post = true).first.code)
    }

    @Test
    fun `an unknown saved scenario falls back to the first one`() {
        enable()
        pick("GET v1/me/credit", "removed_scenario")

        assertEquals(20, JSONObject(call("/v1/me/credit").second).getInt("balance"))
    }

    @Test
    fun `lets unknown paths and methods through`() {
        enable()

        assertGoesToTheServer("/v1/pokemon")
        assertGoesToTheServer("/v1/me/credit/entries/1")
        assertGoesToTheServer("/api/v1/features")
        assertGoesToTheServer("/v1/features", post = true)
    }

    @Test
    fun `a query string does not change the route`() {
        enable()

        val (_, body) = call("/v1/me/credit/entries?cursor=abc&limit=20")

        assertEquals(2, JSONObject(body).getJSONArray("items").length())
    }

    @Test
    fun `settings that cannot be read count as off`() {
        enable()
        factory.create("debug_mock").failWith = IOException("disk")

        assertGoesToTheServer("/v1/features")
    }

    @Test
    fun `every scenario of every route has a JSON asset`() {
        enable()
        MOCK_ROUTES.forEach { route ->
            route.scenarios.forEach { scenario ->
                pick(route.id, scenario.id)

                val (response, body) = call("/${route.pathPattern}", post = route.method == "POST")

                assertEquals("${route.id} ${scenario.id}", scenario.status, response.code)
                JSONObject(body)
            }
        }
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `features ok turns every flag on and all_off turns every flag off`() {
        enable()
        fun flags(): List<Boolean> {
            val features = JSONObject(call("/v1/features").second).getJSONObject("features")
            return features.keys().asSequence().map { features.getBoolean(it) }.toList()
        }

        assertEquals(List(11) { true }, flags())
        pick("GET v1/features", "all_off")
        assertEquals(List(11) { false }, flags())
    }
}
