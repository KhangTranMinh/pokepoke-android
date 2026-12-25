package com.khangtm.pokepoke.feature.featureflag.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.AuthState

/** Null when signed out, or when the session cannot be read. */
internal fun AppResult<AuthState>.userId(): String? =
    ((this as? AppResult.Success)?.value as? AuthState.LoggedIn)?.session?.userId
