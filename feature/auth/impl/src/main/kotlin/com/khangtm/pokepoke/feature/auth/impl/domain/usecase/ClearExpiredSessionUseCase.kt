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
 * The server ended the session (`401`, T25c / T30): like [ClearSessionLocallyUseCase], but does nothing when the user
 * has signed in again in the meantime.
 */
internal fun interface ClearExpiredSessionUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class ClearExpiredSessionUseCaseImpl @Inject constructor(
    private val repository: AuthRepository,
    private val cleaners: @JvmSuppressWildcards Set<SessionCleaner>,
) : ClearExpiredSessionUseCase {

    override suspend fun invoke(): AppResult<Unit> = withContext(NonCancellable) {
        val cleared = repository.clearExpiredSession()
        if (cleared == DataResult.Success(false)) {
            AppResult.Success(Unit)
        } else {
            cleaners.clearAll(cleared.toAppResult().map { })
        }
    }
}
