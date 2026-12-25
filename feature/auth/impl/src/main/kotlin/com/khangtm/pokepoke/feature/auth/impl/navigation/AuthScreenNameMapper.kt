package com.khangtm.pokepoke.feature.auth.impl.navigation

import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey

/** Screen names of `screen_viewed` (backend `docs/api.md` §15.3). */
internal val AuthScreenNameMapper = ScreenNameMapper { key ->
    when (key) {
        is LoginNavKey -> ScreenView("login")
        else -> null
    }
}
