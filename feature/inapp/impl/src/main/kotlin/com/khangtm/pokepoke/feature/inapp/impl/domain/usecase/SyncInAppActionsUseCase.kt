package com.khangtm.pokepoke.feature.inapp.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.inapp.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.inapp.impl.domain.repository.InAppRepository
import javax.inject.Inject

/** Sends what the signed-in user has waiting; also with the `inapp` flag off (backend `docs/api.md` §21.2). */
internal fun interface SyncInAppActionsUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class SyncInAppActionsUseCaseImpl @Inject constructor(
    private val repository: InAppRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
) : SyncInAppActionsUseCase {
    override suspend fun invoke(): AppResult<Unit> {
        val userId = observeAuthState.currentUserId() ?: return AppResult.Success(Unit)
        return repository.flush(userId) { observeAuthState.currentUserId() }.toAppResult()
    }
}
