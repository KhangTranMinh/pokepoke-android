package com.khangtm.pokepoke.feature.profile.impl.navigation

import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.profile.api.SessionsNavKey

/** Screen names of `screen_viewed` (backend `docs/api.md` §15.3). */
internal val ProfileScreenNameMapper = ScreenNameMapper { key ->
    when (key) {
        ProfileNavKey -> ScreenView("profile")
        SessionsNavKey -> ScreenView("sessions")
        else -> null
    }
}
