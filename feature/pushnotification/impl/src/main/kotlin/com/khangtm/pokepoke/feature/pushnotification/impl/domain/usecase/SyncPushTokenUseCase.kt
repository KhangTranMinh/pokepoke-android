package com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.heartbeat.api.InstallationIdProvider
import com.khangtm.pokepoke.feature.pushnotification.api.PushTokenSource
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.model.PushRegistration
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.repository.PushTokenRepository
import javax.inject.Inject

/**
 * Registers the FCM token for the signed-in user when needed (backend `docs/api.md` §21.4). [newToken] is the one FCM
 * just gave, null to ask for the current one.
 */
internal fun interface SyncPushTokenUseCase {
    suspend operator fun invoke(newToken: String?, afterSignIn: Boolean): AppResult<Unit>
}

internal class SyncPushTokenUseCaseImpl @Inject constructor(
    private val repository: PushTokenRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
    private val tokens: PushTokenSource,
    private val installationIds: InstallationIdProvider,
) : SyncPushTokenUseCase {
    override suspend fun invoke(newToken: String?, afterSignIn: Boolean): AppResult<Unit> {
        val userId = observeAuthState.currentUserId() ?: return AppResult.Success(Unit)
        val token = newToken ?: tokens.current() ?: return AppResult.Success(Unit)
        // Without an installation id there is nothing to register under; the next trigger tries again.
        val installationId = (installationIds.get() as? DataResult.Success)?.value ?: return AppResult.Success(Unit)
        return repository.register(PushRegistration(userId, installationId, token), afterSignIn) {
            observeAuthState.currentUserId()
        }.toAppResult()
    }
}
