package com.khangtm.pokepoke.feature.auth.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.auth.api.DeviceSession
import com.khangtm.pokepoke.feature.auth.api.Session
import kotlinx.coroutines.flow.Flow

/** Owns the signed-in session: the backend calls and the copy kept in encrypted storage (docs/design/contracts.md §10). */
internal interface AuthRepository {
    /** Emits `null` while nobody is signed in. */
    fun observeSession(): Flow<DataResult<Session?>>

    /** `POST v1/auth/google`, then stores the tokens and the user. `status` other than `authenticated` is `Network.Parse`. */
    suspend fun loginWithGoogle(idToken: String): DataResult<Session>

    /** `POST v1/auth/logout` with the current refresh token (nothing to send: success). The local session is not touched. */
    suspend fun logout(): DataResult<Unit>

    /** Removes the session from the storage and the memory cache. */
    suspend fun clearSession(): DataResult<Unit>

    /**
     * Like [clearSession] for a session the server ended, but only if nobody signed in again meanwhile; `false` means a
     * newer session is there and nothing was removed.
     */
    suspend fun clearExpiredSession(): DataResult<Boolean>

    /**
     * Removes the data of an app version before T30 (a single `token`, no refresh token); `false` when there is none.
     */
    suspend fun clearLegacySession(): DataResult<Boolean>

    /** `GET v1/me`, then replaces the stored `email` / `displayName` (only while that same user is still signed in). */
    suspend fun refreshAccount(): DataResult<Unit>

    /** `GET v1/me/sessions`, in the server's order. */
    suspend fun getSessions(): DataResult<List<DeviceSession>>

    /** `DELETE v1/me/sessions/{id}`. */
    suspend fun revokeSession(sessionId: String): DataResult<Unit>
}
