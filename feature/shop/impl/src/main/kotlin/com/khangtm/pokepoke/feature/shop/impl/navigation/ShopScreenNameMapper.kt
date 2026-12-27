package com.khangtm.pokepoke.feature.shop.impl.navigation

import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.shop.api.ShopNavKey
import com.khangtm.pokepoke.feature.shop.api.SubscriptionNavKey

/** Screen names of `screen_viewed` (backend `docs/api.md` §15.3): the backend calls the Shop `store`. */
internal val ShopScreenNameMapper = ScreenNameMapper { key ->
    when (key) {
        ShopNavKey -> ScreenView("store")
        SubscriptionNavKey -> ScreenView("subscription")
        else -> null
    }
}
