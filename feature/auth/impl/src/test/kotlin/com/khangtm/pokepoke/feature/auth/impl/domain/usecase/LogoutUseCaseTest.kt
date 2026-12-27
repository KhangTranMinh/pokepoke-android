package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.impl.data.repository.errorJson
import com.khangtm.pokepoke.feature.auth.impl.data.repository.json
import com.khangtm.pokepoke.feature.auth.impl.data.repository.loginResultJson
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LogoutUseCaseTest : AuthUseCaseTestBase() {

    @Test
    fun `logout sends the refresh token without Bearer, then clears the session and every cleaner`() = runTest {
        server.enqueue(json(200, loginResultJson()))
        server.enqueue(MockResponse.Builder().code(204).build())
        login("g")
        server.takeRequest()
        val calls = mutableListOf<String>()

        val result = logout(
            {
                calls += "a"
                AppResult.Success(Unit)
            },
            {
                calls += "b"
                AppResult.Success(Unit)
            },
        )()

        assertEquals(AppResult.Success(Unit), result)
        val request = server.takeRequest()
        assertEquals("/v1/auth/logout", request.url.encodedPath)
        assertEquals("""{"refreshToken":"refresh-1"}""", request.body?.utf8())
        assertNull(request.headers["Authorization"])
        assertEquals(setOf("a", "b"), calls.toSet())
        assertEquals(AppResult.Success(AuthState.LoggedOut), observe().first())
        assertNull(cache.current())
    }

    @Test
    fun `logout still clears everything when the API fails`() = runTest {
        server.enqueue(json(200, loginResultJson()))
        server.enqueue(errorJson(500, "internal_error"))
        login("g")
        var cleaned = false

        val result = logout({
            cleaned = true
            AppResult.Success(Unit)
        })()

        assertEquals(AppResult.Success(Unit), result)
        assertTrue(cleaned)
        assertEquals(AppResult.Success(AuthState.LoggedOut), observe().first())
    }

    @Test
    fun `logout still clears everything when the device is offline`() = runTest {
        server.enqueue(json(200, loginResultJson()))
        login("g")
        server.close()

        assertEquals(AppResult.Success(Unit), logout()())
        assertEquals(AppResult.Success(AuthState.LoggedOut), observe().first())
    }

    @Test
    fun `actions run while signed in and before the logout call, and their failure is ignored`() = runTest {
        server.enqueue(json(200, loginResultJson()))
        server.enqueue(MockResponse.Builder().code(204).build())
        login("g")
        val seen = mutableListOf<String>()

        val result = logoutAfter(
            {
                seen += "${server.requestCount} ${cache.current() != null}"
                AppResult.Failure(AppError.NoConnection)
            },
        )()

        assertEquals(AppResult.Success(Unit), result)
        assertEquals(listOf("1 true"), seen)
        assertEquals(2, server.requestCount)
        assertNull(cache.current())
    }

    @Test
    fun `an action that hangs does not hold up the sign-out`() = runTest {
        server.enqueue(json(200, loginResultJson()))
        server.enqueue(MockResponse.Builder().code(204).build())
        login("g")

        val result = logoutAfter({ awaitCancellation() })()

        assertEquals(AppResult.Success(Unit), result)
        assertEquals(AppResult.Success(AuthState.LoggedOut), observe().first())
    }
}
