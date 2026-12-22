package com.khangtm.pokepoke.feature.auth.impl.data

import com.khangtm.pokepoke.core.common.Clock
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.asDataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.common.flatMap
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.core.securestorage.api.SecureStorage
import com.khangtm.pokepoke.core.securestorage.api.SecureStorageFactory
import com.khangtm.pokepoke.feature.auth.api.DeviceSession
import com.khangtm.pokepoke.feature.auth.api.Session
import java.time.DateTimeException
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.sync.withLock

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

internal class AuthRepositoryImpl @Inject constructor(
    storeFactory: SecureStorageFactory,
    private val api: AuthApi,
    private val tokenCache: SessionTokenCache,
    private val errorCodeParser: HttpErrorCodeParser,
    private val clock: Clock,
) : AuthRepository {

    private val store = storeFactory.create(STORE_NAME)

    /**
     * A session exists only when the refresh token and every user field are present (and the time is a number);
     * anything else is "signed out".
     */
    override fun observeSession(): Flow<DataResult<Session?>> =
        combine(
            store.observe(KEY_REFRESH_TOKEN),
            store.observe(KEY_USER_ID),
            store.observe(KEY_EMAIL),
            store.observe(KEY_DISPLAY_NAME),
            store.observe(KEY_LOGGED_IN_AT),
        ) { refreshToken, userId, email, displayName, loggedInAt ->
            val time = loggedInAt?.toLongOrNull()
            if (refreshToken != null && userId != null && email != null && displayName != null && time != null) {
                Session(userId, email, displayName, time)
            } else {
                null
            }
        }.distinctUntilChanged().asDataResult { DataError.Local.Read(it) }

    override suspend fun loginWithGoogle(idToken: String): DataResult<Session> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            val result = api.loginWithGoogle(GoogleLoginRequestDto(idToken))
            require(result.status == STATUS_AUTHENTICATED) { "Unsupported login status: ${result.status}" }
            val backendSession = requireNotNull(result.session) { "authenticated without a session" }
            val user = requireNotNull(result.user) { "authenticated without a user" }
            LoginData(backendSession, Session(user.id, user.email, user.displayName, clock.nowMillis()))
        }.flatMap { save(it) }

    /** The user id is written last, so observers never see a half-written session. */
    private suspend fun save(data: LoginData): DataResult<Session> =
        dataResultOf({ DataError.Local.Write(it) }) {
            val (tokens, session) = data
            tokenCache.writeLock.withLock {
                store.remove(KEY_LEGACY_TOKEN)
                store.remove(KEY_LEGACY_EXPIRES_AT)
                store.putTokens(tokens)
                store.put(KEY_EMAIL, session.email)
                store.put(KEY_DISPLAY_NAME, session.displayName)
                store.put(KEY_LOGGED_IN_AT, session.loggedInAtEpochMillis.toString())
                store.put(KEY_USER_ID, session.userId)
                tokenCache.set(SessionTokens(tokens.accessToken, tokens.refreshToken))
            }
            session
        }

    /** The storage is read only when the memory cache is empty, without blocking the caller's thread. */
    override suspend fun logout(): DataResult<Unit> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            val refreshToken = tokenCache.cachedRefreshToken() ?: store.get(KEY_REFRESH_TOKEN)
            if (refreshToken != null) api.logout(RefreshTokenDto(refreshToken))
        }

    override suspend fun clearSession(): DataResult<Unit> =
        dataResultOf({ DataError.Local.Write(it) }) { tokenCache.writeLock.withLock { removeAll() } }

    override suspend fun clearExpiredSession(): DataResult<Boolean> =
        dataResultOf({ DataError.Local.Write(it) }) {
            tokenCache.writeLock.withLock {
                if (tokenCache.cachedRefreshToken() != null) return@withLock false
                removeAll()
                true
            }
        }

    override suspend fun clearLegacySession(): DataResult<Boolean> =
        dataResultOf({ DataError.Local.Write(it) }) {
            tokenCache.writeLock.withLock {
                if (store.get(KEY_LEGACY_TOKEN) == null || store.get(KEY_REFRESH_TOKEN) != null) return@withLock false
                removeAll()
                true
            }
        }

    /** Only while holding the write lock. */
    private suspend fun removeAll() {
        tokenCache.set(null)
        store.clear()
    }

    /**
     * Written only if the stored user is still the one the server answered for: a sign-out (or another account) that
     * happened while the request was in flight must not get half a session back.
     */
    override suspend fun refreshAccount(): DataResult<Unit> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) { api.me() }.flatMap { user ->
            dataResultOf({ DataError.Local.Write(it) }) {
                if (store.get(KEY_USER_ID) == user.id) {
                    store.put(KEY_EMAIL, user.email)
                    store.put(KEY_DISPLAY_NAME, user.displayName)
                }
            }
        }

    override suspend fun getSessions(): DataResult<List<DeviceSession>> =
        dataResultOf({ it.toSessionsError() }) {
            api.sessions().items.map {
                DeviceSession(
                    id = it.id,
                    deviceName = it.deviceName,
                    createdAtEpochMillis = Instant.parse(it.createdAt).toEpochMilli(),
                    lastUsedAtEpochMillis = Instant.parse(it.lastUsedAt).toEpochMilli(),
                    isCurrent = it.current,
                )
            }
        }

    override suspend fun revokeSession(sessionId: String): DataResult<Unit> =
        dataResultOf({ it.toSessionsError() }) { api.revokeSession(sessionId) }

    /** A time that is not ISO-8601 is a bad response (`Parse`), not an unexpected crash. */
    private fun Throwable.toSessionsError(): DataError =
        if (this is DateTimeException) DataError.Network.Parse(this) else toNetworkDataError(errorCodeParser)

    private data class LoginData(val tokens: SessionDto, val session: Session)

    internal companion object {
        const val STORE_NAME = "auth"
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_ACCESS_EXPIRES_AT = "access_token_expires_at"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_REFRESH_EXPIRES_AT = "refresh_token_expires_at"

        /** Written by app versions before T30; only read to remove them. */
        const val KEY_LEGACY_TOKEN = "token"
        const val KEY_LEGACY_EXPIRES_AT = "expires_at"
        const val KEY_USER_ID = "user_id"
        const val KEY_EMAIL = "email"
        const val KEY_DISPLAY_NAME = "display_name"
        const val KEY_LOGGED_IN_AT = "logged_in_at"
        const val STATUS_AUTHENTICATED = "authenticated"
    }
}

/** The refresh token goes first: it is the one that cannot be asked for again if a later write fails. */
internal suspend fun SecureStorage.putTokens(session: SessionDto) {
    put(AuthRepositoryImpl.KEY_REFRESH_TOKEN, session.refreshToken)
    put(AuthRepositoryImpl.KEY_REFRESH_EXPIRES_AT, session.refreshTokenExpiresAt)
    put(AuthRepositoryImpl.KEY_ACCESS_TOKEN, session.accessToken)
    put(AuthRepositoryImpl.KEY_ACCESS_EXPIRES_AT, session.accessTokenExpiresAt)
}
