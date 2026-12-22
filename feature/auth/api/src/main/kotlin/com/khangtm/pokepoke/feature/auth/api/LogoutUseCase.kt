package com.khangtm.pokepoke.feature.auth.api

import com.khangtm.pokepoke.core.common.AppResult

/**
 * Used by profile. Clears the session and runs every [SessionCleaner].
 * The session is cleared first; whatever fails, the remaining steps still run; the first error is returned.
 */
fun interface LogoutUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}
