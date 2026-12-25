package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.RevokeSessionUseCase
import com.khangtm.pokepoke.feature.auth.impl.domain.repository.AuthRepository
import javax.inject.Inject

/** `404 not_found` (`DataError.NotFound`) means the session is already gone, which is what the user asked for. */
internal class RevokeSessionUseCaseImpl @Inject constructor(
    private val repository: AuthRepository,
) : RevokeSessionUseCase {
    override suspend fun invoke(sessionId: String): AppResult<Unit> =
        when (val result = repository.revokeSession(sessionId)) {
            is DataResult.Failure ->
                if (result.error == DataError.NotFound) AppResult.Success(Unit) else result.toAppResult()
            is DataResult.Success -> result.toAppResult()
        }
}
