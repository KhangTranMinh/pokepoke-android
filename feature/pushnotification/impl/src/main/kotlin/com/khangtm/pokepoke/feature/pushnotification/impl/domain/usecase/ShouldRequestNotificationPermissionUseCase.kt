package com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.repository.PushNotificationPermissionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * Whether to show the system notification-permission dialog now: only while the navigation bar is visible (onboarding and
 * Login are over), the permission is not granted, and it was never asked before. A read error means "do not ask".
 */
internal fun interface ShouldRequestNotificationPermissionUseCase {
    suspend operator fun invoke(isNavigationBarVisible: Boolean, isGranted: Boolean): AppResult<Boolean>
}

internal class ShouldRequestNotificationPermissionUseCaseImpl @Inject constructor(
    private val repository: PushNotificationPermissionRepository,
) : ShouldRequestNotificationPermissionUseCase {
    override suspend fun invoke(isNavigationBarVisible: Boolean, isGranted: Boolean): AppResult<Boolean> {
        if (!isNavigationBarVisible || isGranted) return AppResult.Success(false)
        return when (val asked = repository.observeAsked().first().toAppResult()) {
            is AppResult.Success -> AppResult.Success(!asked.value)
            is AppResult.Failure -> asked
        }
    }
}
