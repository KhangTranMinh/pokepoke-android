package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.impl.data.repository.errorJson
import com.khangtm.pokepoke.feature.auth.impl.data.repository.json
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RefreshAccountUseCaseTest : SessionsUseCaseTestBase() {

    @Test
    fun `refreshAccount returns Success and a failure is a Failure`() = runTest {
        server.enqueue(json(200, """{"id":"u1","email":"a@b.c","displayName":"A"}"""))
        server.enqueue(errorJson(503, "not_ready"))
        val useCase = RefreshAccountUseCaseImpl(repository)

        assertEquals(AppResult.Success(Unit), useCase())
        assertEquals(AppResult.Failure(AppError.Server(503, "not_ready")), useCase())
    }
}
