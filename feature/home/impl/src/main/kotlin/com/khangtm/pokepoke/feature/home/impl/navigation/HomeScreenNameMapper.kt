package com.khangtm.pokepoke.feature.home.impl.navigation

import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.home.api.HomeNavKey

/** Screen names of `screen_viewed` (backend `docs/api.md` §15.3). */
internal val HomeScreenNameMapper = ScreenNameMapper { key ->
    when (key) {
        HomeNavKey -> ScreenView("home")
        else -> null
    }
}
