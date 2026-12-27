package com.khangtm.pokepoke.feature.appearance.impl.navigation

import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.appearance.api.AppearanceNavKey

/** Screen name of `screen_viewed` (backend `docs/api.md` §15.3). */
internal val AppearanceScreenNameMapper = ScreenNameMapper { key ->
    when (key) {
        AppearanceNavKey -> ScreenView("appearance")
        else -> null
    }
}
