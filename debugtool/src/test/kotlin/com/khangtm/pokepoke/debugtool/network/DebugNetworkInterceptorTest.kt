package com.khangtm.pokepoke.debugtool.network

import java.io.IOException
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

private const val MASK = DebugNetworkInterceptor.MASK

class DebugNetworkInterceptorTest {

    private val server = MockWebServer()
    private val store = NetworkLogStore()
    private val client = OkHttpClient.Builder().addInterceptor(DebugNetworkInterceptor(store)).build()

    @Before
    fun start() = server.start()

    @After
    fun stop() = server.close()

    private fun call(request: Request) = client.newCall(request).execute().use { it.body.string() }

    private fun get(path: String = "/pokemon/25", vararg headers: Pair<String, String>) =
        Request.Builder().url(server.url(path)).apply { headers.forEach { (k, v) -> header(k, v) } }.build()

    @Test
    fun `records method status path duration and bodies of a successful call`() {
        server.enqueue(MockResponse.Builder().code(200).addHeader("Content-Type", "application/json").body("""{"id":25}""").build())

        val body = call(get("/pokemon/25?lang=en"))

        assertEquals("""{"id":25}""", body)
        val entry = store.entries.value.single()
        assertEquals("GET", entry.method)
        assertEquals(200, entry.responseCode)
        assertEquals("/pokemon/25?lang=en", entry.path)
        assertEquals("""{"id":25}""", entry.responseBody)
        assertNull(entry.error)
        assertTrue(entry.durationMs >= 0)
    }

    @Test
    fun `records the request body of a post`() {
        server.enqueue(MockResponse.Builder().code(201).build())
        val request = Request.Builder().url(server.url("/login")).post("""{"user":"a"}""".toRequestBody("application/json".toMediaType())).build()

        call(request)

        val entry = store.entries.value.single()
        assertEquals("POST", entry.method)
        assertEquals("""{"user":"a"}""", entry.requestBody)
        assertEquals(201, entry.responseCode)
    }

    @Test
    fun `masks Authorization and Cookie headers`() {
        server.enqueue(MockResponse.Builder().code(200).addHeader("Set-Cookie", "sid=secret").build())

        call(get(headers = arrayOf("Authorization" to "Bearer secret", "cookie" to "sid=1", "Accept" to "text/plain")))

        val entry = store.entries.value.single()
        val request = entry.requestHeaders.toMap()
        assertEquals(DebugNetworkInterceptor.MASK, request["Authorization"])
        assertEquals(DebugNetworkInterceptor.MASK, request["cookie"])
        assertEquals("text/plain", request["Accept"])
        assertEquals(DebugNetworkInterceptor.MASK, entry.responseHeaders.toMap()["Set-Cookie"])
        assertTrue(entry.requestHeaders.none { "secret" in it.second })
    }

    private fun json(path: String, body: String) = Request.Builder()
        .url(server.url(path))
        .post(body.toRequestBody("application/json".toMediaType()))
        .build()

    private fun enqueueJson(body: String) = server.enqueue(
        MockResponse.Builder().code(200).addHeader("Content-Type", "application/json").body(body).build(),
    )

    /** Sends [requestBody] and returns the entry, after checking that both sides got the real bytes. */
    private fun exchange(path: String, requestBody: String, responseBody: String): NetworkLogEntry {
        enqueueJson(responseBody)

        val received = call(json(path, requestBody))

        assertEquals(responseBody, received)
        assertEquals(requestBody, server.takeRequest().body?.utf8())
        return store.entries.value.first()
    }

    @Test
    fun `masks the tokens of a login response and keeps the expiry times`() {
        val entry = exchange(
            "/v1/auth/google",
            """{"idToken":"google-secret"}""",
            """{"status":"authenticated","session":{"accessToken":"a-secret","accessTokenExpiresAt":"2026-12-22T10:00:00Z",""" +
                """"refreshToken":"r-secret","refreshTokenExpiresAt":"2027-01-22T10:00:00Z"},"user":{"id":"u1"}}""",
        )

        assertEquals("""{"idToken":"$MASK"}""", entry.requestBody)
        assertEquals(
            """{"status":"authenticated","session":{"accessToken":"$MASK","accessTokenExpiresAt":"2026-12-22T10:00:00Z",""" +
                """"refreshToken":"$MASK","refreshTokenExpiresAt":"2027-01-22T10:00:00Z"},"user":{"id":"u1"}}""",
            entry.responseBody,
        )
    }

    @Test
    fun `masks the refresh token sent to refresh and the new pair it returns`() {
        val entry = exchange(
            "/v1/auth/refresh",
            """{"refreshToken":"old-secret"}""",
            """{"session":{"accessToken":"a-secret","refreshToken":"r-secret"}}""",
        )

        assertEquals("""{"refreshToken":"$MASK"}""", entry.requestBody)
        assertEquals("""{"session":{"accessToken":"$MASK","refreshToken":"$MASK"}}""", entry.responseBody)
    }

    @Test
    fun `masks the push token`() {
        val entry = exchange("/v1/me/devices/x/push-token", """{"token":"fcm-secret"}""", "")

        assertEquals(MASK, entry.requestBody)
    }

    @Test
    fun `masks the refresh token sent to logout`() {
        val entry = exchange("/v1/auth/logout", """{"refreshToken":"r-secret"}""", "")

        assertEquals("""{"refreshToken":"$MASK"}""", entry.requestBody)
    }

    @Test
    fun `masks tokens at any depth with any whitespace and escaped characters`() {
        val body = """[{"a":{"b":[{"accessToken"  :
            	"se\"cr\\et\u0041\/x" , "name":"n"}]}},{"idToken" : ""}]"""

        val entry = exchange("/nested", body, body)

        val expected = """[{"a":{"b":[{"accessToken"  :
            	"$MASK" , "name":"n"}]}},{"idToken" : "$MASK"}]"""
        assertEquals(expected, entry.requestBody)
        assertEquals(expected, entry.responseBody)
    }

    @Test
    fun `masks a value that is cut off before its closing quote`() {
        listOf("\"half-a-secr", "\"half\\\"secr", "\"half-a-secr\\", "\"").forEach { cut ->
            val body = """{"id":1,"refreshToken":$cut"""

            val entry = exchange("/cut", body, body)

            assertEquals("""{"id":1,"refreshToken":"$MASK""", entry.requestBody)
            assertEquals("""{"id":1,"refreshToken":"$MASK""", entry.responseBody)
        }
    }

    @Test
    fun `masks a very long value full of escapes`() {
        val body = """{"accessToken":"${"a\\/".repeat(50_000)}"}"""

        val entry = exchange("/long", body, body)

        assertEquals("""{"accessToken":"$MASK"}""", entry.responseBody)
    }

    @Test
    fun `masks the tokens of a request whose call fails`() {
        val request = json("/v1/auth/refresh", """{"refreshToken":"r-secret"}""")
        server.close()

        try {
            call(request)
            fail("expected an IOException")
        } catch (_: IOException) {
        }

        assertEquals("""{"refreshToken":"$MASK"}""", store.entries.value.single().requestBody)
    }

    @Test
    fun `leaves a body without token values untouched`() {
        val body = """{"name":"pikachu","token":"t","accessTokenExpiresAt":"x","refreshToken":null,""" +
            """"note":"send \"idToken\": \"here\"","keys":["accessToken"]}"""

        val entry = exchange("/pokemon", body, body)

        assertEquals(body, entry.requestBody)
        assertEquals(body, entry.responseBody)
    }

    @Test
    fun `keeps error responses with their status code`() {
        server.enqueue(MockResponse.Builder().code(500).addHeader("Content-Type", "text/plain").body("boom").build())

        call(get())

        val entry = store.entries.value.single()
        assertEquals(500, entry.responseCode)
        assertEquals(StatusClass.SERVER_ERROR, entry.statusClass)
        assertEquals("boom", entry.responseBody)
    }

    @Test
    fun `records a failed call with its error and rethrows`() {
        val request = get()
        server.close()

        try {
            call(request)
            fail("expected an IOException")
        } catch (_: IOException) {
        }

        val entry = store.entries.value.single()
        assertNull(entry.responseCode)
        assertNotNull(entry.error)
        assertEquals(StatusClass.ERROR, entry.statusClass)
    }

    @Test
    fun `does not keep a binary body`() {
        server.enqueue(MockResponse.Builder().code(200).addHeader("Content-Type", "image/png").body("PNG").build())

        call(get("/image.png"))

        assertNull(store.entries.value.single().responseBody)
    }

    @Test
    fun `keeps at most 250 KB of a text body and the caller still gets all of it`() {
        val big = "a".repeat(300 * 1024)
        server.enqueue(MockResponse.Builder().code(200).addHeader("Content-Type", "text/plain").body(big).build())

        val received = call(get("/big"))

        assertEquals(big.length, received.length)
        assertEquals(250 * 1024, store.entries.value.single().responseBody?.length)
    }
}
