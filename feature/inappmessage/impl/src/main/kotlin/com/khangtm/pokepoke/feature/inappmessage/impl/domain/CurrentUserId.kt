package com.khangtm.pokepoke.feature.inappmessage.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import kotlinx.coroutines.flow.first

/** Null when signed out, or when the session cannot be read. */
internal fun AppResult<AuthState>.userId(): String? =
    ((this as? AppResult.Success)?.value as? AuthState.LoggedIn)?.session?.userId

internal suspend fun ObserveAuthStateUseCase.currentUserId(): String? = invoke().first().userId()
