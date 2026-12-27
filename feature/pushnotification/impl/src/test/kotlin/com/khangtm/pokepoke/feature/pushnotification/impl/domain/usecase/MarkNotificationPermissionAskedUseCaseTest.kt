package com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkNotificationPermissionAskedUseCaseTest : PushNotificationPermissionUseCaseTestBase() {

    @Test
    fun `a writing failure is a failure`() = runTest {
        store.failWith = IllegalStateException("disk full")

        assertTrue(markAsked() is AppResult.Failure)
    }
}
