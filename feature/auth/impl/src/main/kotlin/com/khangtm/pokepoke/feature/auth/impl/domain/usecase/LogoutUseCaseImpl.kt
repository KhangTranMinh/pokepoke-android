package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.BeforeLogoutAction
import com.khangtm.pokepoke.feature.auth.api.LogoutUseCase
import com.khangtm.pokepoke.feature.auth.impl.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** `POST v1/auth/logout` first (an error or being offline is ignored), then [ClearSessionLocallyUseCase]. */
internal class LogoutUseCaseImpl @Inject constructor(
    private val repository: AuthRepository,
    private val clearSessionLocally: ClearSessionLocallyUseCase,
    private val beforeLogout: @JvmSuppressWildcards Set<BeforeLogoutAction>,
) : LogoutUseCase {

    override suspend fun invoke(): AppResult<Unit> {
        // All at once and for a short while: signing out must not wait for them.
        withTimeoutOrNull(BEFORE_LOGOUT_MILLIS) { coroutineScope { beforeLogout.forEach { launch { it.beforeLogout() } } } }
        repository.logout()
        return clearSessionLocally()
    }

    internal companion object {
        const val BEFORE_LOGOUT_MILLIS = 2_000L
    }
}
