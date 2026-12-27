package com.khangtm.pokepoke.feature.pushnotification.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import kotlinx.coroutines.flow.first

/** Null when signed out, or when the session cannot be read. */
internal suspend fun ObserveAuthStateUseCase.currentUserId(): String? =
    ((invoke().first() as? AppResult.Success)?.value as? AuthState.LoggedIn)?.session?.userId
