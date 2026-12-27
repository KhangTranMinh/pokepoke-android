package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.components

import androidx.compose.runtime.snapshotFlow
import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

/** Who opened an embedded page (the screen of [key]), and the way out once that user is gone. */
internal class PageSession(
    private val observeAuthState: ObserveAuthStateUseCase,
    private val navigator: Navigator,
    private val key: NavKey,
) {
    private var openedBy: String? = null
    private var signedInAs: String? = null

    /** The user who opened the page is still the one signed in: what the page says is theirs. */
    val isOwnerSignedIn: Boolean get() = signedInAs != null && signedInAs == openedBy

    /**
     * Signed out (the backend ended the session) or another user: the page belongs to nobody any more. Replaces it with
     * Login, which comes back to it; only while it is on top, so also when a screen above it goes away. Call once.
     */
    suspend fun closeWhenLost() {
        val userIds = observeAuthState()
            .map { ((it as? AppResult.Success)?.value as? AuthState.LoggedIn)?.session?.userId }
            .onEach { userId ->
                if (openedBy == null) openedBy = userId
                signedInAs = userId
            }
        combine(userIds, snapshotFlow { navigator.backStack.lastOrNull() }) { userId, top ->
            top == key && (userId == null || userId != openedBy)
        }.first { it }
        navigator.execute(NavRequest.ReplaceTop(LoginNavKey(pending = NavRequest.Push(key))))
    }
}
