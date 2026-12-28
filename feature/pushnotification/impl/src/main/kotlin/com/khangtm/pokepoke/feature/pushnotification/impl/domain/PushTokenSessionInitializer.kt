package com.khangtm.pokepoke.feature.pushnotification.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.SessionInitializer
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase.SyncPushTokenUseCase
import javax.inject.Inject

/** After every sign-in: the server dropped the token together with the session before. */
internal class PushTokenSessionInitializer @Inject constructor(
    private val syncToken: SyncPushTokenUseCase,
) : SessionInitializer {
    override suspend fun onLoggedIn(): AppResult<Unit> = syncToken(newToken = null, afterSignIn = true)
}
