package com.khangtm.pokepoke.feature.favourite.impl.navigation

import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.favourite.api.FavouriteNavKey

/** Screen names of `screen_viewed` (backend `docs/api.md` §15.3). */
internal val FavouriteScreenNameMapper = ScreenNameMapper { key ->
    when (key) {
        FavouriteNavKey -> ScreenView("favourite")
        else -> null
    }
}
