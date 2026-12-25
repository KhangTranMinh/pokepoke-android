package com.khangtm.pokepoke.feature.onboarding.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IsOnboardingCompletedUseCaseTest : OnboardingUseCaseTestBase() {

    @Test
    fun `not completed on first launch`() = runTest {
        assertEquals(AppResult.Success(false), isCompleted())
    }

    @Test
    fun `reading failure becomes Unknown`() = runTest {
        val cause = IllegalStateException("disk")
        store.failWith = cause

        assertEquals(AppResult.Failure(AppError.Unknown(cause)), isCompleted())
    }

    @Test
    fun `failure results are failures`() = runTest {
        store.failWith = IllegalStateException("disk")

        assertTrue(isCompleted() is AppResult.Failure)
        assertTrue(complete() is AppResult.Failure)
    }
}
