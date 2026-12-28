package com.khangtm.pokepoke.feature.auth.api

import com.khangtm.pokepoke.core.common.AppResult

/**
 * Used by the Sessions screen of the Me tab. `DELETE v1/me/sessions/{id}`; a session the server no longer has (`404 not_found`)
 * counts as already signed out, so it is `Success` too.
 */
fun interface RevokeSessionUseCase {
    suspend operator fun invoke(sessionId: String): AppResult<Unit>
}
