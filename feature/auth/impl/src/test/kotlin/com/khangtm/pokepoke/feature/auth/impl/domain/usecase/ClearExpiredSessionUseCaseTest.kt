package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import com.khangtm.pokepoke.feature.auth.impl.data.repository.json
import com.khangtm.pokepoke.feature.auth.impl.data.repository.loginResultJson
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ClearExpiredSessionUseCaseTest : AuthUseCaseTestBase() {

    @Test
    fun `an expired session runs no cleaner once someone signed in again`() = runTest {
        server.enqueue(json(200, loginResultJson()))
        login("g")
        var cleaned = 0

        val result = ClearExpiredSessionUseCaseImpl(repository, setOf(SessionCleaner { cleaned++; AppResult.Success(Unit) }))()

        assertEquals(AppResult.Success(Unit), result)
        assertEquals(0, cleaned)
        assertEquals(AppResult.Success(AuthState.LoggedIn(session)), observe().first())
    }
}
