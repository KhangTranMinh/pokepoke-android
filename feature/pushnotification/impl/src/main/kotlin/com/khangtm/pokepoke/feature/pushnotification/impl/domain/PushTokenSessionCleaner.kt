package com.khangtm.pokepoke.feature.pushnotification.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.repository.PushTokenRepository
import javax.inject.Inject

/** Signed out in any way (logout, 401, revoked): the note of the registration goes, without a call. */
internal class PushTokenSessionCleaner @Inject constructor(
    private val repository: PushTokenRepository,
) : SessionCleaner {
    override suspend fun clear(): AppResult<Unit> = repository.forget().toAppResult()
}
