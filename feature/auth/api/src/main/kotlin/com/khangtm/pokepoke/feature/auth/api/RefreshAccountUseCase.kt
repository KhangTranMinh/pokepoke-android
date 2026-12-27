package com.khangtm.pokepoke.feature.auth.api

import com.khangtm.pokepoke.core.common.AppResult

/**
 * Used by the Me tab, when the tab turns "signed in": `GET v1/me`, then the stored `displayName` / `email` are replaced by the
 * server's. A `Failure` (offline, server error) leaves the stored data as it is; the caller ignores it.
 */
fun interface RefreshAccountUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}
