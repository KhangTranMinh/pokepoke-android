package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.SessionInitializer
import com.khangtm.pokepoke.feature.auth.impl.data.repository.AuthRepositoryImpl
import com.khangtm.pokepoke.feature.auth.impl.data.repository.errorJson
import com.khangtm.pokepoke.feature.auth.impl.data.repository.json
import com.khangtm.pokepoke.feature.auth.impl.data.repository.loginResultJson
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginUseCaseTest : AuthUseCaseTestBase() {

    private fun loginWith(vararg initializers: SessionInitializer) = LoginUseCaseImpl(repository, initializers.toSet(), appScope)

    @Test
    fun `a valid token saves the session and returns LoggedIn`() = runTest {
        server.enqueue(json(200, loginResultJson()))

        assertEquals(AppResult.Success(LoginOutcome.LoggedIn(session)), login("g-token"))
        assertEquals("access-1", store.get(AuthRepositoryImpl.KEY_ACCESS_TOKEN))
    }

    @Test
    fun `initializers run after a login, with the new token already stored, and a failure does not block it`() = runTest {
        server.enqueue(json(200, loginResultJson()))
        val calls = mutableListOf<String?>()
        val ok = SessionInitializer {
            calls += store.get(AuthRepositoryImpl.KEY_ACCESS_TOKEN)
            AppResult.Success(Unit)
        }
        val failing = SessionInitializer {
            calls += "failing"
            AppResult.Failure(AppError.NoConnection)
        }

        assertEquals(AppResult.Success(LoginOutcome.LoggedIn(session)), loginWith(failing, ok)("g-token"))

        assertEquals(setOf("failing", "access-1"), calls.toSet())
        assertEquals(2, calls.size)
        assertEquals("access-1", store.get(AuthRepositoryImpl.KEY_ACCESS_TOKEN))
    }

    @Test
    fun `a hanging initializer does not hold the login back`() = runTest {
        server.enqueue(json(200, loginResultJson()))
        val started = CompletableDeferred<Unit>()
        val hang = SessionInitializer {
            started.complete(Unit)
            awaitCancellation()
        }

        assertEquals(AppResult.Success(LoginOutcome.LoggedIn(session)), loginWith(hang)("g-token"))

        assertTrue(started.isCompleted)
        appScope.cancel()
    }

    @Test
    fun `initializers do not run when the login fails`() = runTest {
        var called = 0
        val initializer = SessionInitializer {
            called++
            AppResult.Success(Unit)
        }
        server.enqueue(errorJson(401, "invalid_google_token"))
        loginWith(initializer)("bad")
        server.enqueue(errorJson(429, "rate_limited"))
        loginWith(initializer)("t")
        assertEquals(0, called)
    }

    @Test
    fun `401 invalid_google_token is the InvalidGoogleToken outcome and writes nothing`() = runTest {
        server.enqueue(errorJson(401, "invalid_google_token"))

        assertEquals(AppResult.Success(LoginOutcome.InvalidGoogleToken), login("bad"))
        assertEquals(false, store.hasBeenWritten)
    }

    @Test
    fun `another 401 or other HTTP errors are Failure with the error code`() = runTest {
        server.enqueue(errorJson(401, "unauthorized"))
        server.enqueue(errorJson(409, "account_conflict"))
        server.enqueue(errorJson(429, "rate_limited"))

        assertEquals(AppResult.Failure(AppError.Server(401, "unauthorized")), login("t"))
        assertEquals(AppResult.Failure(AppError.Server(409, "account_conflict")), login("t"))
        assertEquals(AppResult.Failure(AppError.Server(429, "rate_limited")), login("t"))
    }

    @Test
    fun `an unknown status is Failure Unknown`() = runTest {
        server.enqueue(json(200, """{"status":"mfa_required"}"""))

        assertTrue((login("t") as AppResult.Failure).error is AppError.Unknown)
    }

    @Test
    fun `a storage error while saving is a Failure`() = runTest {
        server.enqueue(json(200, loginResultJson()))
        val cause = IllegalStateException("disk full")
        store.failWith = cause

        assertEquals(AppResult.Failure(AppError.Unknown(cause)), login("t"))
    }
}
