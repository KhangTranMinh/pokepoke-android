package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.DeviceSession
import com.khangtm.pokepoke.feature.auth.impl.data.repository.json
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetSessionsUseCaseTest : SessionsUseCaseTestBase() {

    private fun session(id: String, lastUsed: String, current: Boolean = false) =
        """{"id":"$id","deviceName":"Device $id","createdAt":"2026-11-01T00:00:00Z","lastUsedAt":"$lastUsed","current":$current}"""

    @Test
    fun `sessions are sorted with this device first, then the most recently used`() = runTest {
        server.enqueue(
            json(
                200,
                """{"items":[${session("old", "2026-12-01T00:00:00Z")},${session("here", "2026-11-05T00:00:00Z", true)},""" +
                    """${session("new", "2026-12-08T00:00:00Z")}]}""",
            ),
        )

        val result = GetSessionsUseCaseImpl(repository)() as AppResult.Success

        assertEquals(listOf("here", "new", "old"), result.value.map(DeviceSession::id))
    }

    @Test
    fun `a failure becomes the matching AppError`() = runTest {
        server.close()

        assertEquals(AppResult.Failure(AppError.NoConnection), GetSessionsUseCaseImpl(repository)())
    }
}
