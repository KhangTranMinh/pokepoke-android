package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.map
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import com.khangtm.pokepoke.feature.auth.impl.domain.clearAll
import com.khangtm.pokepoke.feature.auth.impl.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

/**
 * The app was upgraded from a version with a single session token (T30): the backend no longer accepts it, so that
 * session is removed and every cleaner runs, once, without any API call. Does nothing otherwise.
 */
internal fun interface DiscardLegacySessionUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class DiscardLegacySessionUseCaseImpl @Inject constructor(
    private val repository: AuthRepository,
    private val cleaners: @JvmSuppressWildcards Set<SessionCleaner>,
) : DiscardLegacySessionUseCase {

    override suspend fun invoke(): AppResult<Unit> = withContext(NonCancellable) {
        when (val cleared = repository.clearLegacySession()) {
            is DataResult.Success -> if (cleared.value) cleaners.clearAll(AppResult.Success(Unit)) else AppResult.Success(Unit)
            is DataResult.Failure -> cleared.toAppResult().map { }
        }
    }
}
