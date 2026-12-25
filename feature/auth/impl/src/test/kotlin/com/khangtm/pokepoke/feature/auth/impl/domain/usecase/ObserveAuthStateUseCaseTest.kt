package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import app.cash.turbine.test
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.impl.data.repository.json
import com.khangtm.pokepoke.feature.auth.impl.data.repository.loginResultJson
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveAuthStateUseCaseTest : AuthUseCaseTestBase() {

    @Test
    fun `observe emits LoggedOut, then LoggedIn after login, then LoggedOut after logout`() = runTest {
        server.enqueue(json(200, loginResultJson()))
        server.enqueue(MockResponse.Builder().code(204).build())

        // Turbine waits for each item: the answer of the server comes back on an OkHttp thread.
        observe().test {
            assertEquals(AppResult.Success(AuthState.LoggedOut), awaitItem())
            login("g")
            assertEquals(AppResult.Success(AuthState.LoggedIn(session)), awaitItem())
            logout()()
            assertEquals(AppResult.Success(AuthState.LoggedOut), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `observe maps a storage error to Failure`() = runTest {
        store.failWith = IllegalStateException("decrypt")

        // The exception may be copied (stack trace recovery) on its way through the flow: compare type and message.
        val error = (observe().first() as AppResult.Failure).error
        assertEquals("decrypt", (error as AppError.Unknown).cause?.message)
    }
}
