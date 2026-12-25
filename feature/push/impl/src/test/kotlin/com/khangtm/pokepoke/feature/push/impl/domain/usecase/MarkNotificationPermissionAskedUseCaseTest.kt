package com.khangtm.pokepoke.feature.push.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkNotificationPermissionAskedUseCaseTest : PushPermissionUseCaseTestBase() {

    @Test
    fun `a writing failure is a failure`() = runTest {
        store.failWith = IllegalStateException("disk full")

        assertTrue(markAsked() is AppResult.Failure)
    }
}
