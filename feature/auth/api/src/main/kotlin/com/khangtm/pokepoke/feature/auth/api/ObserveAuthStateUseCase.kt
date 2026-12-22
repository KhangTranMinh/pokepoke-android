package com.khangtm.pokepoke.feature.auth.api

import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.flow.Flow

/** Used by favourite, profile (and the auth interceptor). Emits again on every login / logout. */
fun interface ObserveAuthStateUseCase {
    operator fun invoke(): Flow<AppResult<AuthState>>
}
