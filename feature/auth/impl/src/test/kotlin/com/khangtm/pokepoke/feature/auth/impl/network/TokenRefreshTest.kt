package com.khangtm.pokepoke.feature.auth.impl.network

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.core.network.createTestApiServiceFactory
import com.khangtm.pokepoke.core.securestorage.api.FakeSecureStorageFactory
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import com.khangtm.pokepoke.feature.auth.impl.data.local.SessionTokenCache
import com.khangtm.pokepoke.feature.auth.impl.data.local.SessionTokens
import com.khangtm.pokepoke.feature.auth.impl.data.remote.AuthApi
import com.khangtm.pokepoke.feature.auth.impl.data.remote.RefreshTokenDto
import com.khangtm.pokepoke.feature.auth.impl.data.remote.SessionRefresher
import com.khangtm.pokepoke.feature.auth.impl.data.repository.AuthRepositoryImpl
import com.khangtm.pokepoke.feature.auth.impl.data.repository.TestErrorCodeParser
import com.khangtm.pokepoke.feature.auth.impl.data.repository.errorJson
import com.khangtm.pokepoke.feature.auth.impl.data.repository.json
import com.khangtm.pokepoke.feature.auth.impl.data.repository.sessionJson
import com.khangtm.pokepoke.feature.auth.impl.domain.usecase.ClearExpiredSessionUseCaseImpl
import java.io.IOException
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException

/**
 * `401 token_expired` with the real OkHttp dispatcher (at most 5 calls per host): real time, real threads.
 * The fake server accepts only `a2`; `a1` is expired.
 */
class TokenRefreshTest {

    private val factory = FakeSecureStorageFactory()
    private val store = factory.create(AuthRepositoryImpl.STORE_NAME)
    private val cache = SessionTokenCache(factory)
    private val cleaned = AtomicInteger()
    private val requests = CopyOnWriteArrayList<RecordedRequest>()
    private lateinit var server: MockWebServer
    private lateinit var api: AuthApi

    /** Answers of the server; each test changes what it needs. */
    private var refreshResponse: () -> MockResponse = { json(200, """{"session":${sessionJson("a2", "r2")}}""") }
    private var meResponse: (String?) -> MockResponse = { authorization ->
        if (authorization == "Bearer a2") json(200, USER) else errorJson(401, "token_expired")
    }

    /** Holds the refresh answer back until released, after telling that the request arrived. */
    private val refreshArrived = CountDownLatch(1)
    private var refreshGate: CountDownLatch? = null

    @Before
    fun setUp() {
        server = MockWebServer().apply {
            dispatcher = object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse {
                    requests += request
                    if (request.url.encodedPath != "/v1/auth/refresh") return meResponse(request.headers["Authorization"])
                    refreshArrived.countDown()
                    refreshGate?.await(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    return refreshResponse()
                }
            }
            start()
        }
        val unusedApi = createTestApiServiceFactory(server.url("/").toString()).create<AuthApi>()
        val repository = AuthRepositoryImpl(factory, unusedApi, cache, TestErrorCodeParser) { 1L }
        val cleaners = setOf(
            SessionCleaner {
                cleaned.incrementAndGet()
                AppResult.Success(Unit)
            },
        )
        val clear = ClearExpiredSessionUseCaseImpl(repository, cleaners)
        val refresher = SessionRefresher(factory, { api }, cache, TestErrorCodeParser)
        val interceptor = BearerInterceptor(cache, refresher, { clear }, CoroutineScope(Dispatchers.Unconfined))
        api = createTestApiServiceFactory(server.url("/").toString(), setOf(interceptor)).create<AuthApi>()
        runBlocking {
            store.put(AuthRepositoryImpl.KEY_ACCESS_TOKEN, "a1")
            store.put(AuthRepositoryImpl.KEY_REFRESH_TOKEN, "r1")
        }
    }

    @After
    fun tearDown() {
        refreshGate?.countDown()
        server.close()
    }

    private fun realTime(block: suspend CoroutineScope.() -> Unit) =
        runBlocking { withTimeout(TIMEOUT_SECONDS * 1_000) { block() } }

    private fun paths() = requests.map { it.url.encodedPath }

    private fun refreshCount() = paths().count { it == "/v1/auth/refresh" }

    private suspend fun meResult(): Throwable? = try {
        api.me()
        null
    } catch (e: HttpException) {
        e
    } catch (e: IOException) {
        e
    }

    private fun CoroutineScope.meInParallel(count: Int): List<Deferred<Throwable?>> =
        List(count) { async(Dispatchers.Default) { meResult() } }

    private fun awaitRefreshRequest() = assertTrue(refreshArrived.await(TIMEOUT_SECONDS, TimeUnit.SECONDS))

    /** Time for the other requests to get their `401` and queue behind the refresh. */
    private suspend fun letRequestsQueue() = delay(QUEUE_MILLIS)

    private fun Throwable?.errorBody(): String? = (this as HttpException).response()?.errorBody()?.string()

    @Test
    fun `token_expired refreshes once without Bearer, resends and stores the new pair`() = realTime {
        assertNull(meResult())

        assertEquals(listOf("/v1/me", "/v1/auth/refresh", "/v1/me"), paths())
        assertNull(requests[1].headers["Authorization"])
        assertNull(requests[1].headers[BearerInterceptor.SKIP_AUTH_HEADER])
        assertEquals("""{"refreshToken":"r1"}""", requests[1].body?.utf8())
        assertEquals("Bearer a2", requests[2].headers["Authorization"])
        assertEquals(SessionTokens("a2", "r2"), cache.current()?.tokens)
        assertEquals("a2", store.get(AuthRepositoryImpl.KEY_ACCESS_TOKEN))
        assertEquals("r2", store.get(AuthRepositoryImpl.KEY_REFRESH_TOKEN))
        assertEquals("2026-12-22T08:15:00Z", store.get(AuthRepositoryImpl.KEY_ACCESS_EXPIRES_AT))
        assertEquals("2027-02-20T08:00:00Z", store.get(AuthRepositoryImpl.KEY_REFRESH_EXPIRES_AT))
        assertEquals(0, cleaned.get())
    }

    @Test
    fun `more parallel requests than the dispatcher allows share one refresh and all succeed`() = realTime {
        refreshGate = CountDownLatch(1)
        val calls = meInParallel(PARALLEL)
        awaitRefreshRequest()
        letRequestsQueue()
        refreshGate?.countDown()

        assertEquals(List(PARALLEL) { null }, calls.awaitAll())
        assertEquals(1, refreshCount())
    }

    @Test
    fun `a refused refresh token ends the session once and every caller gets its 401 with the body`() = realTime {
        refreshResponse = { errorJson(401, "unauthorized") }
        refreshGate = CountDownLatch(1)
        val calls = meInParallel(PARALLEL)
        awaitRefreshRequest()
        letRequestsQueue()
        refreshGate?.countDown()

        val errors = calls.awaitAll()

        assertTrue(errors.all { (it as HttpException).code() == 401 })
        assertTrue(checkNotNull(errors.first().errorBody()).contains("token_expired"))
        assertEquals(1, refreshCount())
        assertEquals(1, cleaned.get())
        assertNull(cache.current())
        assertNull(store.observe(AuthRepositoryImpl.KEY_REFRESH_TOKEN).first())
    }

    @Test
    fun `a refresh without a deciding answer keeps the session and is tried again later`() = realTime {
        val answers = listOf(
            errorJson(500, "internal_error"),
            errorJson(429, "rate_limited"),
            errorJson(400, "invalid_body"),
            json(200, "not json"),
        )
        answers.forEach { answer ->
            refreshResponse = { answer }
            assertTrue(meResult() is IOException)
        }

        assertEquals(answers.size, refreshCount())
        assertEquals(SessionTokens("a1", "r1"), cache.current()?.tokens)
        assertEquals("r1", store.get(AuthRepositoryImpl.KEY_REFRESH_TOKEN))
        assertEquals(0, cleaned.get())
    }

    @Test
    fun `requests waiting for a refresh that fails do not each start another`() = realTime {
        refreshResponse = { errorJson(500, "internal_error") }
        refreshGate = CountDownLatch(1)
        // The 5 that the dispatcher runs at once: all of them are waiting when the refresh fails.
        val calls = meInParallel(HOST_LIMIT)
        awaitRefreshRequest()
        letRequestsQueue()
        refreshGate?.countDown()

        assertTrue(calls.awaitAll().all { it is IOException })
        assertEquals(1, refreshCount())
        assertEquals("r1", cache.cachedRefreshToken())
    }

    @Test
    fun `a resend that is still token_expired is returned without a second refresh`() = realTime {
        meResponse = { errorJson(401, "token_expired") }

        val error = meResult()

        assertTrue(checkNotNull(error.errorBody()).contains("token_expired"))
        assertEquals(1, refreshCount())
        assertEquals(3, requests.size)
        assertEquals("r2", cache.cachedRefreshToken())
        assertEquals(0, cleaned.get())
    }

    @Test
    fun `a resend that is unauthorized ends the session`() = realTime {
        meResponse = { authorization -> errorJson(401, if (authorization == "Bearer a2") "unauthorized" else "token_expired") }

        assertEquals(401, (meResult() as HttpException).code())

        assertEquals(1, cleaned.get())
        assertNull(cache.current())
    }

    @Test
    fun `a 401 with an unreadable code ends the session without a refresh`() = realTime {
        meResponse = { json(401, "nope") }

        meResult()

        assertEquals(0, refreshCount())
        assertEquals(1, cleaned.get())
    }

    @Test
    fun `cancelling the request that triggered the refresh still saves the new pair`() = realTime {
        refreshGate = CountDownLatch(1)
        val call = launch(Dispatchers.Default) { api.me() }
        awaitRefreshRequest()

        call.cancel()
        call.join()
        refreshGate?.countDown()

        while (store.get(AuthRepositoryImpl.KEY_ACCESS_TOKEN) != "a2") delay(10)
        assertEquals(SessionTokens("a2", "r2"), cache.current()?.tokens)
    }

    @Test
    fun `a refresh that finishes after a sign-out writes nothing back`() = realTime {
        refreshGate = CountDownLatch(1)
        val call = async(Dispatchers.Default) { meResult() }
        awaitRefreshRequest()

        cache.set(null)
        store.clear()
        refreshGate?.countDown()

        assertEquals(401, (call.await() as HttpException).code())
        assertNull(cache.current())
        assertNull(store.get(AuthRepositoryImpl.KEY_REFRESH_TOKEN))
        assertEquals(2, requests.size)
    }

    @Test
    fun `a late answer of the old refresh, good or 401, leaves a new login alone`() {
        listOf(refreshResponse, { errorJson(401, "unauthorized") }).forEach { answer ->
            realTime {
                refreshResponse = answer
                val gate = CountDownLatch(1)
                refreshGate = gate
                cache.set(SessionTokens("a1", "r1"))
                val before = refreshCount()
                val call = async(Dispatchers.Default) { meResult() }
                while (refreshCount() == before) delay(10)

                cache.set(SessionTokens("b1", "rb"))
                store.put(AuthRepositoryImpl.KEY_REFRESH_TOKEN, "rb")
                gate.countDown()

                assertEquals(401, (call.await() as HttpException).code())
                assertEquals(SessionTokens("b1", "rb"), cache.current()?.tokens)
                assertEquals("rb", store.get(AuthRepositoryImpl.KEY_REFRESH_TOKEN))
                assertEquals(0, cleaned.get())
            }
        }
    }

    @Test
    fun `a storage error after the refresh keeps the new pair in memory`() = realTime {
        refreshGate = CountDownLatch(1)
        val call = async(Dispatchers.Default) { meResult() }
        awaitRefreshRequest()
        store.failWith = IllegalStateException("disk full")
        refreshGate?.countDown()

        assertNull(call.await())
        assertEquals(SessionTokens("a2", "r2"), cache.current()?.tokens)
    }

    @Test
    fun `logout sends no Bearer and never refreshes`() = realTime {
        meResponse = { errorJson(401, "token_expired") }

        try {
            api.logout(RefreshTokenDto("r1"))
        } catch (e: HttpException) {
            assertEquals(401, e.code())
        }

        assertNull(requests.single().headers["Authorization"])
        assertEquals(0, refreshCount())
    }

    private companion object {
        const val TIMEOUT_SECONDS = 20L
        const val QUEUE_MILLIS = 500L
        const val PARALLEL = 10
        const val HOST_LIMIT = 5
        const val USER = """{"id":"u1","email":"ash@example.com","displayName":"Ash"}"""
    }
}
