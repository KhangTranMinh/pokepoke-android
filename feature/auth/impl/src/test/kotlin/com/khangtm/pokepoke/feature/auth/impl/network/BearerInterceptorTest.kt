package com.khangtm.pokepoke.feature.auth.impl.network

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.core.network.createTestApiServiceFactory
import com.khangtm.pokepoke.core.securestorage.api.FakeSecureStorageFactory
import com.khangtm.pokepoke.feature.auth.impl.data.local.SessionTokenCache
import com.khangtm.pokepoke.feature.auth.impl.data.local.SessionTokens
import com.khangtm.pokepoke.feature.auth.impl.data.remote.AuthApi
import com.khangtm.pokepoke.feature.auth.impl.data.remote.GoogleLoginRequestDto
import com.khangtm.pokepoke.feature.auth.impl.data.remote.SessionRefresher
import com.khangtm.pokepoke.feature.auth.impl.data.repository.TestErrorCodeParser
import com.khangtm.pokepoke.feature.auth.impl.data.repository.errorJson
import com.khangtm.pokepoke.feature.auth.impl.data.repository.json
import com.khangtm.pokepoke.feature.auth.impl.data.repository.loginResultJson
import com.khangtm.pokepoke.feature.auth.impl.domain.usecase.ClearExpiredSessionUseCase
import dagger.Lazy
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException

@OptIn(ExperimentalCoroutinesApi::class)
class BearerInterceptorTest {

    private lateinit var server: MockWebServer
    private val factory = FakeSecureStorageFactory()
    private val cache = SessionTokenCache(factory)
    private var clearCalls = 0
    private val scope = TestScope(UnconfinedTestDispatcher())

    private lateinit var api: AuthApi

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        val clear = ClearExpiredSessionUseCase {
            clearCalls++
            AppResult.Success(Unit)
        }
        val interceptor = interceptor(clear)
        api = createTestApiServiceFactory(server.url("/").toString(), setOf(interceptor)).create<AuthApi>()
    }

    /** The HTTP error the call fails with (a 4xx / 5xx), or `null` when it succeeds. */
    private suspend fun failureOf(call: suspend () -> Unit): HttpException? = try {
        call()
        null
    } catch (e: HttpException) {
        e
    }

    private fun interceptor(clear: ClearExpiredSessionUseCase): BearerInterceptor {
        val refresher = SessionRefresher(factory, { api }, cache, TestErrorCodeParser)
        return BearerInterceptor(cache, refresher, Lazy { clear }, scope)
    }

    private fun signIn() = cache.set(SessionTokens("tok-1", "ref-1"))

    @After
    fun tearDown() {
        server.close()
    }

    @Test
    fun `adds the Bearer token while a session exists`() = runTest {
        signIn()
        server.enqueue(MockResponse.Builder().code(204).build())

        api.revokeSession("s")

        assertEquals("Bearer tok-1", server.takeRequest().headers["Authorization"])
    }

    @Test
    fun `sends no Authorization header without a session`() = runTest {
        server.enqueue(MockResponse.Builder().code(204).build())

        api.revokeSession("s")

        assertNull(server.takeRequest().headers["Authorization"])
    }

    @Test
    fun `the login request carries no token and no internal header even with a session`() = runTest {
        signIn()
        server.enqueue(json(200, loginResultJson()))

        api.loginWithGoogle(GoogleLoginRequestDto("g"))

        val request = server.takeRequest()
        assertNull(request.headers["Authorization"])
        assertNull(request.headers[BearerInterceptor.SKIP_AUTH_HEADER])
    }

    @Test
    fun `401 to a request with the token ends the local session once`() = runTest {
        signIn()
        server.enqueue(errorJson(401, "unauthorized"))
        server.enqueue(errorJson(401, "unauthorized"))

        repeat(2) { failureOf { api.me() } }

        assertEquals(1, clearCalls)
        assertNull(cache.current())
    }

    @Test
    fun `401 is still returned to the caller`() = runTest {
        signIn()
        server.enqueue(errorJson(401, "unauthorized"))

        val error = failureOf { api.me() }

        assertEquals(401, error?.code())
    }

    @Test
    fun `401 to a request without the token does nothing`() = runTest {
        server.enqueue(errorJson(401, "unauthorized"))

        failureOf { api.me() }

        assertEquals(0, clearCalls)
    }

    @Test
    fun `401 to the login request does not end an existing session`() = runTest {
        signIn()
        server.enqueue(errorJson(401, "invalid_google_token"))

        failureOf { api.loginWithGoogle(GoogleLoginRequestDto("bad")) }

        assertEquals(0, clearCalls)
        assertEquals("tok-1", cache.current()?.tokens?.accessToken)
    }

    @Test
    fun `other errors keep the session`() = runTest {
        signIn()
        server.enqueue(errorJson(500, "internal_error"))

        failureOf { api.me() }

        assertEquals(0, clearCalls)
        assertEquals("tok-1", cache.current()?.tokens?.accessToken)
    }

    /** Same shape as the heartbeat endpoint (backend api.md §11): the real API lives in `:feature:heartbeat:impl`. */
    private interface HeartbeatLikeApi {
        @retrofit2.http.POST("v1/heartbeat")
        suspend fun send()
    }

    @Test
    fun `401 from v1 heartbeat keeps the session and still carries the token`() = runTest {
        signIn()
        server.enqueue(errorJson(401, "unauthorized"))
        val heartbeat = createTestApiServiceFactory(
            server.url("/").toString(),
            setOf(interceptor(ClearExpiredSessionUseCase { clearCalls++; AppResult.Success(Unit) })),
        ).create<HeartbeatLikeApi>()

        try {
            heartbeat.send()
        } catch (e: HttpException) {
            assertEquals(401, e.code())
        }

        assertEquals("Bearer tok-1", server.takeRequest().headers["Authorization"])
        assertEquals(0, clearCalls)
        assertEquals("tok-1", cache.current()?.tokens?.accessToken)
    }
}
