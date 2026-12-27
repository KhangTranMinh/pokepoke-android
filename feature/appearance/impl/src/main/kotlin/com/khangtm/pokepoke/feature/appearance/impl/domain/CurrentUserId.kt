package com.khangtm.pokepoke.feature.appearance.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Null when signed out, or when the session cannot be read. */
internal fun AppResult<AuthState>.userId(): String? =
    ((this as? AppResult.Success)?.value as? AuthState.LoggedIn)?.session?.userId

internal suspend fun ObserveAuthStateUseCase.currentUserId(): String? = invoke().first().userId()

/** Returns once the user signed in at the start is gone: signed out, or somebody else. */
internal suspend fun ObserveAuthStateUseCase.awaitOwnerGone() {
    val userIds = invoke().map { it.userId() }
    val owner = userIds.first()
    userIds.first { it == null || it != owner }
}
