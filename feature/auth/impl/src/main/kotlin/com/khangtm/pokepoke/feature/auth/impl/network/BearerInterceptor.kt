package com.khangtm.pokepoke.feature.auth.impl.network

import com.khangtm.pokepoke.core.common.ApplicationScope
import com.khangtm.pokepoke.feature.auth.impl.data.local.SessionTokenCache
import com.khangtm.pokepoke.feature.auth.impl.data.local.TokenSnapshot
import com.khangtm.pokepoke.feature.auth.impl.data.remote.RefreshOutcome
import com.khangtm.pokepoke.feature.auth.impl.data.remote.SessionRefresher
import com.khangtm.pokepoke.feature.auth.impl.domain.usecase.ClearExpiredSessionUseCase
import dagger.Lazy
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

/**
 * Adds `Authorization: Bearer <access token>` while a session exists and handles a `401` to a request that carried it
 * (backend `docs/api.md` §8, T25c, T30). The token comes from [SessionTokenCache], not from the encrypted storage.
 *
 * - `token_expired`: [SessionRefresher] gets a new pair (one refresh at a time) and the request is sent again, once.
 *   If the refresh token is refused the session is over and the `401` is returned. If the refresh gets no deciding
 *   answer (network, `5xx`, `429`) the call fails with an [IOException] and the user stays signed in.
 * - any other code: the backend no longer knows the session, so it is removed and every `SessionCleaner` runs, once, on
 *   the application scope (no logout call). The open screen stays as it is; the next action that needs sign-in asks
 *   for it again.
 *
 * A request marked [SKIP_AUTH_HEADER] (login, refresh, logout) or sent while signed out is left alone, and so is a
 * `401` to `v1/heartbeat`: that endpoint must never sign the user out (backend `docs/api.md` §11.1).
 *
 * [clearSession] is `Lazy`: it ends up at the repository, which needs the `OkHttpClient` this interceptor belongs to.
 */
internal class BearerInterceptor @Inject constructor(
    private val tokenCache: SessionTokenCache,
    private val refresher: SessionRefresher,
    private val clearSession: Lazy<ClearExpiredSessionUseCase>,
    @ApplicationScope private val scope: CoroutineScope,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.header(SKIP_AUTH_HEADER) != null) {
            return chain.proceed(request.newBuilder().removeHeader(SKIP_AUTH_HEADER).build())
        }
        val session = tokenCache.current() ?: return chain.proceed(request)
        val response = chain.proceed(request.authorized(session))
        if (response.code != UNAUTHORIZED || request.url.encodedPath.endsWith(HEARTBEAT_PATH)) return response
        if (refresher.errorCode(response) != TOKEN_EXPIRED) {
            endSession(session)
            return response
        }
        return when (val outcome = refresher.refresh(session)) {
            is RefreshOutcome.Resend -> {
                response.close() // OkHttp refuses a second proceed while the first response is open.
                resend(chain, request, outcome.session)
            }
            RefreshOutcome.SessionExpired -> {
                clearLocally()
                response
            }
            RefreshOutcome.SessionChanged -> response
            RefreshOutcome.Unavailable -> {
                response.close()
                throw IOException("Could not refresh the access token")
            }
        }
    }

    /** Never refreshes again: a `token_expired` here is returned as it is, so there is no loop. */
    private fun resend(chain: Interceptor.Chain, request: Request, session: TokenSnapshot): Response {
        val response = chain.proceed(request.authorized(session))
        if (response.code == UNAUTHORIZED && refresher.errorCode(response) != TOKEN_EXPIRED) endSession(session)
        return response
    }

    private fun Request.authorized(session: TokenSnapshot): Request =
        newBuilder().header(AUTHORIZATION, "$BEARER ${session.tokens.accessToken}").build()

    private fun endSession(session: TokenSnapshot) {
        if (tokenCache.clearIfAccessToken(session.tokens.accessToken)) clearLocally()
    }

    private fun clearLocally() {
        scope.launch { clearSession.get()() }
    }

    internal companion object {
        const val AUTHORIZATION = "Authorization"
        const val BEARER = "Bearer"

        /** Set by a request that must not carry the token; removed before the request is sent. */
        const val SKIP_AUTH_HEADER = com.khangtm.pokepoke.feature.auth.api.SKIP_AUTH_HEADER
        const val UNAUTHORIZED = 401
        const val TOKEN_EXPIRED = "token_expired"

        /** Last segments of the heartbeat endpoint; a `401` from it never ends the session. */
        const val HEARTBEAT_PATH = "v1/heartbeat"
    }
}
