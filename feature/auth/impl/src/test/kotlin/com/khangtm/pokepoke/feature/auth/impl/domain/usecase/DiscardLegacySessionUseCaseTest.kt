package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import com.khangtm.pokepoke.feature.auth.impl.data.repository.AuthRepositoryImpl
import com.khangtm.pokepoke.feature.auth.impl.domain.SessionStartupImpl
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DiscardLegacySessionUseCaseTest : AuthUseCaseTestBase() {

    @Test
    fun `startup removes a session from before T30, runs the cleaners once and calls no API`() = runTest {
        store.put(AuthRepositoryImpl.KEY_LEGACY_TOKEN, "old")
        store.put(AuthRepositoryImpl.KEY_USER_ID, "u1")
        var cleaned = 0
        val startup = SessionStartupImpl(
            DiscardLegacySessionUseCaseImpl(repository, setOf(SessionCleaner { cleaned++; AppResult.Success(Unit) })),
            appScope,
            UnconfinedTestDispatcher(testScheduler),
        )

        startup.start()
        startup.start()

        assertEquals(1, cleaned)
        assertNull(store.get(AuthRepositoryImpl.KEY_LEGACY_TOKEN))
        assertNull(store.get(AuthRepositoryImpl.KEY_USER_ID))
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `startup on a fresh install runs no cleaner`() = runTest {
        var cleaned = 0

        DiscardLegacySessionUseCaseImpl(repository, setOf(SessionCleaner { cleaned++; AppResult.Success(Unit) }))()

        assertEquals(0, cleaned)
    }
}
