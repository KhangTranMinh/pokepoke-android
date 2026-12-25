package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.impl.data.repository.json
import com.khangtm.pokepoke.feature.auth.impl.data.repository.loginResultJson
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClearSessionLocallyUseCaseTest : AuthUseCaseTestBase() {

    @Test
    fun `clearing locally does not call the API`() = runTest {
        server.enqueue(json(200, loginResultJson()))
        login("g")
        server.takeRequest()

        assertEquals(AppResult.Success(Unit), clearLocally()())

        assertEquals(1, server.requestCount)
        assertEquals(AppResult.Success(AuthState.LoggedOut), observe().first())
    }

    @Test
    fun `cancelling the caller does not stop the cleaners`() = runTest {
        val started = CompletableDeferred<Unit>()
        val finish = CompletableDeferred<Unit>()
        var finished = false
        val job = launch {
            clearLocally({
                started.complete(Unit)
                finish.await()
                finished = true
                AppResult.Success(Unit)
            })()
        }
        started.await()

        job.cancel()
        finish.complete(Unit)
        job.join()

        assertTrue(finished)
        assertEquals(AppResult.Success(AuthState.LoggedOut), observe().first())
    }

    @Test
    fun `a failing cleaner does not stop the others and its error is returned`() = runTest {
        val error = AppError.Unknown(IllegalStateException("db"))
        var otherCalled = false

        val result = clearLocally(
            { AppResult.Failure(error) },
            {
                otherCalled = true
                AppResult.Success(Unit)
            },
        )()

        assertEquals(AppResult.Failure(error), result)
        assertTrue(otherCalled)
    }

    @Test
    fun `a failing clearSession still runs the cleaners and its error is the first one`() = runTest {
        val cause = IllegalStateException("disk")
        store.failWith = cause
        var cleanerCalled = false

        val result = clearLocally(
            {
                cleanerCalled = true
                AppResult.Failure(AppError.NotFound)
            },
        )()

        assertEquals(AppResult.Failure(AppError.Unknown(cause)), result)
        assertTrue(cleanerCalled)
    }

    @Test
    fun `clearing with no cleaner succeeds`() = runTest {
        assertEquals(AppResult.Success(Unit), clearLocally()())
    }
}
