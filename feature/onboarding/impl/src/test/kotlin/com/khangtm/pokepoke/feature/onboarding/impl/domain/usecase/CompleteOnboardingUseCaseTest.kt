package com.khangtm.pokepoke.feature.onboarding.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CompleteOnboardingUseCaseTest : OnboardingUseCaseTestBase() {

    @Test
    fun `completed after completeOnboarding`() = runTest {
        assertEquals(AppResult.Success(Unit), complete())

        assertEquals(AppResult.Success(true), isCompleted())
    }

    @Test
    fun `writing failure becomes Unknown and nothing is stored`() = runTest {
        val cause = IllegalStateException("disk full")
        store.failWith = cause

        assertEquals(AppResult.Failure(AppError.Unknown(cause)), complete())

        store.failWith = null
        assertEquals(AppResult.Success(false), isCompleted())
    }
}
