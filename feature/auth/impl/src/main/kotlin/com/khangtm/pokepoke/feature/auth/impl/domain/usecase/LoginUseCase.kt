package com.khangtm.pokepoke.feature.auth.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.ApplicationScope
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.map
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.auth.api.SessionInitializer
import com.khangtm.pokepoke.feature.auth.impl.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Business result of a login attempt (layers.md §3). A technical error is a `Failure`, not an outcome. */
internal sealed interface LoginOutcome {
    data class LoggedIn(val session: Session) : LoginOutcome

    /** The backend refused the Google ID token (`401 invalid_google_token`). */
    data object InvalidGoogleToken : LoginOutcome
}

/** Signs in with the Google ID token the device gave; the backend creates the account on the first sign-in. */
internal fun interface LoginUseCase {
    suspend operator fun invoke(idToken: String): AppResult<LoginOutcome>
}

/**
 * After a successful login starts every [SessionInitializer] on the application scope and returns `LoggedIn` at once,
 * without waiting for them (T25f): a slow or hanging initializer never keeps the Login screen open, and a failure is
 * ignored. The session is already saved, so the initializers' requests carry the new Bearer token.
 */
internal class LoginUseCaseImpl @Inject constructor(
    private val repository: AuthRepository,
    private val initializers: @JvmSuppressWildcards Set<SessionInitializer>,
    @ApplicationScope private val scope: CoroutineScope,
) : LoginUseCase {

    override suspend fun invoke(idToken: String): AppResult<LoginOutcome> {
        val result = repository.loginWithGoogle(idToken)
        val error = (result as? DataResult.Failure)?.error
        if (error is DataError.Network.Http && error.code == HTTP_UNAUTHORIZED && error.errorCode == INVALID_GOOGLE_TOKEN) {
            return AppResult.Success(LoginOutcome.InvalidGoogleToken)
        }
        if (result is DataResult.Success) initializers.forEach { initializer -> scope.launch { initializer.onLoggedIn() } }
        return result.toAppResult().map { LoginOutcome.LoggedIn(it) }
    }

    private companion object {
        const val HTTP_UNAUTHORIZED = 401
        const val INVALID_GOOGLE_TOKEN = "invalid_google_token"
    }
}
