package com.khangtm.pokepoke.feature.auth.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.core.network.createTestApiServiceFactory
import com.khangtm.pokepoke.core.securestorage.api.FakeSecureStorageFactory
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.auth.impl.data.local.SessionTokenCache
import com.khangtm.pokepoke.feature.auth.impl.data.local.SessionTokens
import com.khangtm.pokepoke.feature.auth.impl.data.remote.AuthApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AuthRepositoryTest {

    private lateinit var server: MockWebServer
    private val factory = FakeSecureStorageFactory()
    private val store = factory.create(AuthRepositoryImpl.STORE_NAME)
    private val cache = SessionTokenCache(factory)
    private val session = Session("0190d0f2-aaaa", "ash@example.com", "Ash", 1_700_000_000_000L)

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
    }

    @After
    fun tearDown() {
        server.close()
    }

    private fun repository(): AuthRepositoryImpl {
        val api = createTestApiServiceFactory(server.url("/").toString()).create<AuthApi>()
        return AuthRepositoryImpl(factory, api, cache, TestErrorCodeParser) { 1_700_000_000_000L }
    }

    private fun failure(error: DataError) = DataResult.Failure(error)

    // --- loginWithGoogle ---------------------------------------------------------------------------------------

    @Test
    fun `login posts the id token and stores both tokens, their expiry and the user`() = runTest {
        server.enqueue(json(200, loginResultJson()))
        val repository = repository()

        assertEquals(DataResult.Success(session), repository.loginWithGoogle("google-id-token"))

        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/v1/auth/google", request.url.encodedPath)
        assertEquals("""{"idToken":"google-id-token"}""", request.body?.utf8())
        assertEquals("access-1", store.get(AuthRepositoryImpl.KEY_ACCESS_TOKEN))
        assertEquals("2026-12-22T08:15:00Z", store.get(AuthRepositoryImpl.KEY_ACCESS_EXPIRES_AT))
        assertEquals("refresh-1", store.get(AuthRepositoryImpl.KEY_REFRESH_TOKEN))
        assertEquals("2027-02-20T08:00:00Z", store.get(AuthRepositoryImpl.KEY_REFRESH_EXPIRES_AT))
        assertEquals("0190d0f2-aaaa", store.get(AuthRepositoryImpl.KEY_USER_ID))
        assertEquals("ash@example.com", store.get(AuthRepositoryImpl.KEY_EMAIL))
        assertEquals("Ash", store.get(AuthRepositoryImpl.KEY_DISPLAY_NAME))
        assertEquals("1700000000000", store.get(AuthRepositoryImpl.KEY_LOGGED_IN_AT))
        assertEquals(SessionTokens("access-1", "refresh-1"), cache.current()?.tokens)
        assertEquals(DataResult.Success(session), repository.observeSession().first())
    }

    @Test
    fun `401 invalid_google_token is Http with its code and stores nothing`() = runTest {
        server.enqueue(errorJson(401, "invalid_google_token"))

        assertEquals(failure(DataError.Network.Http(401, "invalid_google_token")), repository().loginWithGoogle("bad"))

        assertEquals(false, store.hasBeenWritten)
        assertNull(cache.current())
    }

    @Test
    fun `409 and 429 keep the error code`() = runTest {
        server.enqueue(errorJson(409, "account_conflict"))
        server.enqueue(errorJson(429, "rate_limited"))
        val repository = repository()

        assertEquals(failure(DataError.Network.Http(409, "account_conflict")), repository.loginWithGoogle("t"))
        assertEquals(failure(DataError.Network.Http(429, "rate_limited")), repository.loginWithGoogle("t"))
        assertEquals(false, store.hasBeenWritten)
    }

    @Test
    fun `a status other than authenticated is a Parse error and stores nothing`() = runTest {
        server.enqueue(
            json(200, """{"status":"mfa_required","mfaToken":"z","mfaExpiresAt":"2026-12-01T08:05:00Z","methods":["totp"]}"""),
        )

        val error = (repository().loginWithGoogle("t") as DataResult.Failure).error

        assertTrue(error is DataError.Network.Parse)
        assertEquals(false, store.hasBeenWritten)
    }

    @Test
    fun `authenticated without a session or a user is a Parse error`() = runTest {
        server.enqueue(json(200, """{"status":"authenticated"}"""))

        assertTrue((repository().loginWithGoogle("t") as DataResult.Failure).error is DataError.Network.Parse)
    }

    @Test
    fun `a refused connection is NoConnection`() = runTest {
        server.close()

        assertEquals(failure(DataError.Network.NoConnection), repository().loginWithGoogle("t"))
    }

    @Test
    fun `a storage error while saving is Local Write and the token is not cached`() = runTest {
        server.enqueue(json(200, loginResultJson()))
        val cause = IllegalStateException("disk full")
        store.failWith = cause

        val result = repository().loginWithGoogle("t")

        assertEquals(failure(DataError.Local.Write(cause)), result)
        store.failWith = null
        assertNull(cache.current())
    }

    // --- logout ------------------------------------------------------------------------------------------------

    @Test
    fun `logout posts the refresh token and accepts 204 without touching the local session`() = runTest {
        server.enqueue(json(200, loginResultJson()))
        server.enqueue(MockResponse.Builder().code(204).build())
        val repository = repository()
        repository.loginWithGoogle("t")
        server.takeRequest()

        assertEquals(DataResult.Success(Unit), repository.logout())

        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/v1/auth/logout", request.url.encodedPath)
        assertEquals("""{"refreshToken":"refresh-1"}""", request.body?.utf8())
        assertEquals(DataResult.Success(session), repository.observeSession().first())
    }

    @Test
    fun `logout error is a Failure`() = runTest {
        store.put(AuthRepositoryImpl.KEY_REFRESH_TOKEN, "refresh-1")
        server.enqueue(errorJson(500, "internal_error"))

        assertEquals(failure(DataError.Network.Http(500, "internal_error")), repository().logout())
    }

    @Test
    fun `logout reads the stored refresh token when none is in memory`() = runTest {
        store.put(AuthRepositoryImpl.KEY_REFRESH_TOKEN, "stored")
        server.enqueue(MockResponse.Builder().code(204).build())

        repository().logout()

        assertEquals("""{"refreshToken":"stored"}""", server.takeRequest().body?.utf8())
    }

    @Test
    fun `logout without a refresh token sends nothing`() = runTest {
        assertEquals(DataResult.Success(Unit), repository().logout())

        assertEquals(0, server.requestCount)
    }

    // --- expired and legacy sessions ------------------------------------------------------------------------------

    @Test
    fun `a session from before T30 reads as signed out and is removed once`() = runTest {
        seedLegacySession()
        val repository = repository()
        assertEquals(DataResult.Success(null), repository.observeSession().first())

        assertEquals(DataResult.Success(true), repository.clearLegacySession())

        assertEquals(emptySet<String>(), store.observeKeys().first())
        assertEquals(DataResult.Success(false), repository.clearLegacySession())
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `a fresh install and a current session are not legacy`() = runTest {
        val repository = repository()
        assertEquals(DataResult.Success(false), repository.clearLegacySession())
        server.enqueue(json(200, loginResultJson()))
        repository.loginWithGoogle("t")

        assertEquals(DataResult.Success(false), repository.clearLegacySession())
        assertEquals(DataResult.Success(session), repository.observeSession().first())
    }

    @Test
    fun `login removes the legacy keys`() = runTest {
        seedLegacySession()
        server.enqueue(json(200, loginResultJson()))

        repository().loginWithGoogle("t")

        assertNull(store.get(AuthRepositoryImpl.KEY_LEGACY_TOKEN))
        assertNull(store.get(AuthRepositoryImpl.KEY_LEGACY_EXPIRES_AT))
    }

    @Test
    fun `an expired session is not cleared once someone signed in again`() = runTest {
        server.enqueue(json(200, loginResultJson()))
        val repository = repository()
        repository.loginWithGoogle("t")

        assertEquals(DataResult.Success(false), repository.clearExpiredSession())
        assertEquals(DataResult.Success(session), repository.observeSession().first())

        cache.set(null)
        assertEquals(DataResult.Success(true), repository.clearExpiredSession())
        assertEquals(DataResult.Success(null), repository.observeSession().first())
    }

    private suspend fun seedLegacySession() {
        store.put(AuthRepositoryImpl.KEY_LEGACY_TOKEN, "old")
        store.put(AuthRepositoryImpl.KEY_LEGACY_EXPIRES_AT, "2027-01-30T08:00:00Z")
        store.put(AuthRepositoryImpl.KEY_EMAIL, session.email)
        store.put(AuthRepositoryImpl.KEY_DISPLAY_NAME, session.displayName)
        store.put(AuthRepositoryImpl.KEY_LOGGED_IN_AT, "1700000000000")
        store.put(AuthRepositoryImpl.KEY_USER_ID, session.userId)
    }

    // --- session in storage --------------------------------------------------------------------------------------

    @Test
    fun `no session before anything was written`() = runTest {
        assertEquals(DataResult.Success(null), repository().observeSession().first())
    }

    @Test
    fun `clearSession removes everything and forgets the cached token`() = runTest {
        server.enqueue(json(200, loginResultJson()))
        val repository = repository()
        repository.loginWithGoogle("t")

        assertEquals(DataResult.Success(Unit), repository.clearSession())

        assertEquals(DataResult.Success(null), repository.observeSession().first())
        assertNull(store.get(AuthRepositoryImpl.KEY_REFRESH_TOKEN))
        assertNull(cache.current())
    }

    @Test
    fun `a half-written or corrupt session reads as signed out`() = runTest {
        store.put(AuthRepositoryImpl.KEY_REFRESH_TOKEN, "r")
        store.put(AuthRepositoryImpl.KEY_USER_ID, "u1")
        store.put(AuthRepositoryImpl.KEY_EMAIL, "a@b.c")
        store.put(AuthRepositoryImpl.KEY_DISPLAY_NAME, "A")
        assertEquals(DataResult.Success(null), repository().observeSession().first())

        store.put(AuthRepositoryImpl.KEY_LOGGED_IN_AT, "not-a-number")
        assertEquals(DataResult.Success(null), repository().observeSession().first())
    }

    @Test
    fun `storage error while reading becomes Local Read`() = runTest {
        store.failWith = IllegalStateException("decrypt")

        // The exception may be copied (stack trace recovery) on its way through the flow: compare type and message.
        val error = (repository().observeSession().first() as DataResult.Failure).error
        assertEquals("decrypt", (error as DataError.Local.Read).cause.message)
        assertTrue(error.cause is IllegalStateException)
    }

    @Test
    fun `storage error while clearing becomes Local Write`() = runTest {
        val cause = IllegalStateException("disk full")
        store.failWith = cause

        assertEquals(failure(DataError.Local.Write(cause)), repository().clearSession())
    }

    @Test
    fun `works again once the storage recovers`() = runTest {
        store.failWith = IllegalStateException("disk")
        val repository = repository()
        assertTrue(repository.observeSession().first() is DataResult.Failure)

        store.failWith = null
        server.enqueue(json(200, loginResultJson()))
        assertEquals(DataResult.Success(session), repository.loginWithGoogle("t"))
        assertEquals(DataResult.Success(session), repository.observeSession().first())
    }

}
