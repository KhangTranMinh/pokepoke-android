package com.khangtm.pokepoke.feature.inappmessage.impl

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.Session

internal fun signedIn(userId: String) =
    AppResult.Success(AuthState.LoggedIn(Session(userId, "a@b.c", "Ash", 0)))
