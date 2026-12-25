package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.LogoutUseCase
import com.khangtm.pokepoke.feature.auth.impl.domain.repository.AuthRepository
import javax.inject.Inject

/** `POST v1/auth/logout` first (an error or being offline is ignored), then [ClearSessionLocallyUseCase]. */
internal class LogoutUseCaseImpl @Inject constructor(
    private val repository: AuthRepository,
    private val clearSessionLocally: ClearSessionLocallyUseCase,
) : LogoutUseCase {

    override suspend fun invoke(): AppResult<Unit> {
        repository.logout()
        return clearSessionLocally()
    }
}
