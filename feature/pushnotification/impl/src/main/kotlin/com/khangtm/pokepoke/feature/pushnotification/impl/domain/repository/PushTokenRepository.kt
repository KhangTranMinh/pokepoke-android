package com.khangtm.pokepoke.feature.pushnotification.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.model.PushRegistration

internal interface PushTokenRepository {

    /**
     * Tells the server, unless it was already told for this user and token. After a sign-in it is told again in any
     * case: the server dropped the token with the old session. Nothing is sent when [currentUserId] no longer gives the
     * user of [registration], or while signing out.
     */
    suspend fun register(
        registration: PushRegistration,
        afterSignIn: Boolean,
        currentUserId: suspend () -> String?,
    ): DataResult<Unit>

    /** Before the sign-out: no registration still on its way may arrive after this. */
    suspend fun unregister(installationId: String): DataResult<Unit>

    /** The session is gone: only the local note is removed. */
    suspend fun forget(): DataResult<Unit>
}
