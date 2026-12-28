package com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.pushnotification.impl.data.repository.PushNotificationPermissionRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ShouldRequestNotificationPermissionUseCaseTest : PushNotificationPermissionUseCaseTestBase() {

    @Test
    fun `asks when the bar is visible, not granted and never asked`() = runTest {
        assertEquals(AppResult.Success(true), shouldRequest(isNavigationBarVisible = true, isGranted = false))
    }

    @Test
    fun `does not ask while the bar is hidden (onboarding, Login)`() = runTest {
        assertEquals(AppResult.Success(false), shouldRequest(isNavigationBarVisible = false, isGranted = false))
    }

    @Test
    fun `does not ask when already granted`() = runTest {
        assertEquals(AppResult.Success(false), shouldRequest(isNavigationBarVisible = true, isGranted = true))
    }

    @Test
    fun `does not ask again once marked as asked`() = runTest {
        assertEquals(AppResult.Success(Unit), markAsked())

        assertEquals(AppResult.Success(false), shouldRequest(isNavigationBarVisible = true, isGranted = false))
        assertEquals(true, store.observeBoolean(PushNotificationPermissionRepositoryImpl.KEY_ASKED).first())
    }

    @Test
    fun `a reading failure is a failure, not an ask`() = runTest {
        val cause = IllegalStateException("disk")
        store.failWith = cause

        assertEquals(AppResult.Failure(AppError.Unknown(cause)), shouldRequest(isNavigationBarVisible = true, isGranted = false))
    }
}
