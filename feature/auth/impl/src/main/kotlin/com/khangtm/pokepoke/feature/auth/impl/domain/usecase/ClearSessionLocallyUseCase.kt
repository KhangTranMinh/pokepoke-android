package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import com.khangtm.pokepoke.feature.auth.impl.domain.clearAll
import com.khangtm.pokepoke.feature.auth.impl.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

/**
 * Ends the session on this device only: clears it first, then every cleaner; keeps going after an error and returns
 * the first one. Used by logout.
 */
internal fun interface ClearSessionLocallyUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class ClearSessionLocallyUseCaseImpl @Inject constructor(
    private val repository: AuthRepository,
    private val cleaners: @JvmSuppressWildcards Set<SessionCleaner>,
) : ClearSessionLocallyUseCase {

    /**
     * Not cancellable: the screen that started a logout can go away while a cleaner is still working (the Me tab is
     * left as soon as the session is gone); half a logout would leave the user's data on the device.
     */
    override suspend fun invoke(): AppResult<Unit> = withContext(NonCancellable) {
        cleaners.clearAll(repository.clearSession().toAppResult())
    }
}
