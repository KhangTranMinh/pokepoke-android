package com.khangtm.pokepoke.feature.details.impl.navigation

import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.details.api.DetailsNavKey

/** Screen names of `screen_viewed` (backend `docs/api.md` §15.3). */
internal val DetailsScreenNameMapper = ScreenNameMapper { key ->
    when (key) {
        is DetailsNavKey -> ScreenView("details", key.pokemonId)
        else -> null
    }
}
