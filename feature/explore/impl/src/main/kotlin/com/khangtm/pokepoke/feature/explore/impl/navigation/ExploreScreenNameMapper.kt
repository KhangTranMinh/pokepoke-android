package com.khangtm.pokepoke.feature.explore.impl.navigation

import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey

/** Screen names of `screen_viewed` (backend `docs/api.md` §15.3). */
internal val ExploreScreenNameMapper = ScreenNameMapper { key ->
    when (key) {
        ExploreNavKey -> ScreenView("explore")
        else -> null
    }
}
