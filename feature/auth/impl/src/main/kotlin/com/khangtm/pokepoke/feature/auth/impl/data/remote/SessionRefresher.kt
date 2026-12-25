package com.khangtm.pokepoke.feature.auth.impl.data.remote

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.core.securestorage.api.SecureStorageFactory
import com.khangtm.pokepoke.feature.auth.impl.data.local.SessionTokenCache
import com.khangtm.pokepoke.feature.auth.impl.data.local.SessionTokens
import com.khangtm.pokepoke.feature.auth.impl.data.local.TokenSnapshot
import com.khangtm.pokepoke.feature.auth.impl.data.repository.AuthRepositoryImpl
import com.khangtm.pokepoke.feature.auth.impl.data.repository.putTokens
import dagger.Lazy
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.withLock
import okhttp3.Response
import retrofit2.HttpException

/** What to do with a request that was answered `401 token_expired`. */
internal sealed interface RefreshOutcome {
    /** Send the request again, once, with these tokens (same session). */
    data class Resend(val session: TokenSnapshot) : RefreshOutcome

    /** The server refused the refresh token: the session is over, the caller removes it. */
    data object SessionExpired : RefreshOutcome

    /** The user signed out or in again meanwhile: the request belongs to a session that is gone. */
    data object SessionChanged : RefreshOutcome

    /** No answer that decides anything (network, `5xx`, `429`, unreadable body): stay signed in, try again later. */
    data object Unavailable : RefreshOutcome
}

/**
 * `POST v1/auth/refresh`, one at a time (backend `docs/api.md` §8, T30). Called by the interceptor on an OkHttp thread
 * and blocks it.
 *
 * The request is run with `Call.execute()` on that thread: a queued (`suspend`) call would wait for one of the 5 slots
 * per host that the waiting requests themselves hold. It is a call of its own, so cancelling the request that
 * triggered it does not lose the answer after the server has already rotated the token.
 */
@Singleton
internal class SessionRefresher @Inject constructor(
    storeFactory: SecureStorageFactory,
    private val api: Lazy<AuthApi>,
    private val tokenCache: SessionTokenCache,
    private val errorCodeParser: HttpErrorCodeParser,
) {
    private val store = storeFactory.create(AuthRepositoryImpl.STORE_NAME)
    private val refreshLock = Any()

    /** Refreshes that ended [RefreshOutcome.Unavailable]; whoever was waiting for one of them does not start another. */
    private val failures = AtomicInteger()

    /** The `error.code` of an error response. Only peeks: the body stays readable for the caller. */
    fun errorCode(response: Response): String? = runBlocking {
        val code = dataResultOf({ DataError.Unexpected(it) }) {
            errorCodeParser.parse(response.peekBody(MAX_ERROR_BODY_BYTES).string())
        }
        (code as? DataResult.Success)?.value
    }

    /** [used] is what the rejected request was sent with. */
    fun refresh(used: TokenSnapshot): RefreshOutcome {
        val failuresSeen = failures.get()
        return synchronized(refreshLock) {
            val now = tokenCache.current()
            when {
                now == null || now.generation != used.generation -> RefreshOutcome.SessionChanged
                // Someone else refreshed while this request was on its way or waiting.
                now.tokens.accessToken != used.tokens.accessToken -> RefreshOutcome.Resend(now)
                failures.get() != failuresSeen -> RefreshOutcome.Unavailable
                else -> runBlocking { requestNewTokens(now) }
            }
        }
    }

    private suspend fun requestNewTokens(session: TokenSnapshot): RefreshOutcome {
        val usedRefreshToken = session.tokens.refreshToken
        val result = dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            val response = api.get().refresh(RefreshTokenDto(usedRefreshToken)).execute()
            if (!response.isSuccessful) throw HttpException(response)
            requireNotNull(response.body()) { "refresh without a body" }.session
        }
        return when (result) {
            is DataResult.Success -> save(session, result.value)
            is DataResult.Failure -> {
                val error = result.error
                if (error is DataError.Network.Http && error.code == HTTP_UNAUTHORIZED) {
                    if (tokenCache.clearIfRefreshToken(usedRefreshToken)) {
                        RefreshOutcome.SessionExpired
                    } else {
                        RefreshOutcome.SessionChanged
                    }
                } else {
                    failures.incrementAndGet()
                    RefreshOutcome.Unavailable
                }
            }
        }
    }

    /** Memory first: if the storage write fails the new pair still works until the process ends. */
    private suspend fun save(used: TokenSnapshot, session: SessionDto): RefreshOutcome = tokenCache.writeLock.withLock {
        val tokens = SessionTokens(session.accessToken, session.refreshToken)
        if (!tokenCache.rotate(used.tokens.refreshToken, tokens)) return@withLock RefreshOutcome.SessionChanged
        dataResultOf({ DataError.Local.Write(it) }) { store.putTokens(session) }
        RefreshOutcome.Resend(TokenSnapshot(tokens, used.generation))
    }

    private companion object {
        const val HTTP_UNAUTHORIZED = 401
        const val MAX_ERROR_BODY_BYTES = 16L * 1024
    }
}
