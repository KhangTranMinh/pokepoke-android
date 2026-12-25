package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.impl.data.repository.errorJson
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import org.junit.Assert.assertEquals
import org.junit.Test

class RevokeSessionUseCaseTest : SessionsUseCaseTestBase() {

    @Test
    fun `revoke succeeds on 204`() = runTest {
        server.enqueue(MockResponse.Builder().code(204).build())

        assertEquals(AppResult.Success(Unit), RevokeSessionUseCaseImpl(repository)("s2"))
    }

    @Test
    fun `revoke treats 404 not_found as already signed out`() = runTest {
        server.enqueue(errorJson(404, "not_found"))

        assertEquals(AppResult.Success(Unit), RevokeSessionUseCaseImpl(repository)("gone"))
    }

    @Test
    fun `revoke with any other error is a Failure`() = runTest {
        server.enqueue(errorJson(429, "rate_limited"))
        server.enqueue(errorJson(401, "unauthorized"))
        val useCase = RevokeSessionUseCaseImpl(repository)

        assertEquals(AppResult.Failure(AppError.Server(429, "rate_limited")), useCase("s2"))
        assertEquals(AppResult.Failure(AppError.Server(401, "unauthorized")), useCase("s2"))
    }
}
