package com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository.InAppMessageRepository
import javax.inject.Inject

/** Sends what the signed-in user has waiting; also with the `inapp_message` flag off (backend `docs/api.md` §21.2). */
internal fun interface SyncInAppMessageActionsUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class SyncInAppMessageActionsUseCaseImpl @Inject constructor(
    private val repository: InAppMessageRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
) : SyncInAppMessageActionsUseCase {
    override suspend fun invoke(): AppResult<Unit> {
        val userId = observeAuthState.currentUserId() ?: return AppResult.Success(Unit)
        return repository.flush(userId) { observeAuthState.currentUserId() }.toAppResult()
    }
}
