package com.khangtm.pokepoke.feature.auth.impl.data.local

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.securestorage.api.SecureStorageFactory
import com.khangtm.pokepoke.feature.auth.impl.data.repository.AuthRepositoryImpl
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex

/** The pair of tokens of a signed-in session (backend `docs/api.md` §2). */
internal data class SessionTokens(val accessToken: String, val refreshToken: String)

/**
 * [tokens] and the session they belong to: [generation] changes on login and on every sign-out, not on a refresh, so
 * "the same session with newer tokens" can be told apart from "another session".
 */
internal data class TokenSnapshot(val tokens: SessionTokens, val generation: Int)

/**
 * The session tokens in memory, so the OkHttp interceptor does not read the encrypted storage on every request
 * (T25c, T30). Loaded from the storage on first use; login, refresh and sign-out update it.
 *
 * [writeLock] serialises everything that writes the tokens to the storage (login, refresh, sign-out), so the check
 * "is this still the same session" and the write that follows it cannot be separated by another write.
 */
@Singleton
internal class SessionTokenCache @Inject constructor(storeFactory: SecureStorageFactory) {

    val writeLock = Mutex()

    private val store = storeFactory.create(AuthRepositoryImpl.STORE_NAME)
    private val lock = Any()
    private var loaded = false
    private var tokens: SessionTokens? = null
    private var generation = 0

    /**
     * `null` when signed out (or when the storage cannot be read: then the next call tries again). The first read may
     * block, so it is only for OkHttp threads.
     */
    fun current(): TokenSnapshot? = synchronized(lock) {
        if (!loaded) load()
        tokens?.let { TokenSnapshot(it, generation) }
    }

    /** The refresh token if it is already in memory; never reads the storage. */
    fun cachedRefreshToken(): String? = synchronized(lock) { tokens?.refreshToken }

    /** A new session (login) or none (sign-out). */
    fun set(value: SessionTokens?) = synchronized(lock) {
        tokens = value
        loaded = true
        generation++
    }

    /** The result of a refresh: kept only if [usedRefreshToken] is still the current one. */
    fun rotate(usedRefreshToken: String, value: SessionTokens): Boolean = synchronized(lock) {
        if (tokens?.refreshToken != usedRefreshToken) return@synchronized false
        tokens = value
        true
    }

    /** Signs out only if [accessToken] is still the current one: of several 401s at once, only the first one wins. */
    fun clearIfAccessToken(accessToken: String): Boolean = clearIf { it.accessToken == accessToken }

    /** Signs out only if [refreshToken] is still the current one: a late answer must not end a newer session. */
    fun clearIfRefreshToken(refreshToken: String): Boolean = clearIf { it.refreshToken == refreshToken }

    private fun clearIf(matches: (SessionTokens) -> Boolean): Boolean = synchronized(lock) {
        val value = tokens
        if (value == null || !matches(value)) return@synchronized false
        tokens = null
        generation++
        true
    }

    private fun load() {
        val result = runBlocking {
            dataResultOf({ DataError.Local.Read(it) }) {
                val access = store.get(AuthRepositoryImpl.KEY_ACCESS_TOKEN)
                val refresh = store.get(AuthRepositoryImpl.KEY_REFRESH_TOKEN)
                if (access != null && refresh != null) SessionTokens(access, refresh) else null
            }
        }
        if (result is DataResult.Success) {
            tokens = result.value
            loaded = true
        }
    }
}
