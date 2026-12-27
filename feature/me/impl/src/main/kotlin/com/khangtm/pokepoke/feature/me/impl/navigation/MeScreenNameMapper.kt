package com.khangtm.pokepoke.feature.me.impl.navigation

import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.me.api.MeNavKey
import com.khangtm.pokepoke.feature.me.api.SessionsNavKey

/** Screen names of `screen_viewed` (backend `docs/api.md` §15.3). */
internal val MeScreenNameMapper = ScreenNameMapper { key ->
    when (key) {
        MeNavKey -> ScreenView("me")
        SessionsNavKey -> ScreenView("sessions")
        else -> null
    }
}
