package com.khangtm.pokepoke.feature.shop.impl.navigation

import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.shop.api.SubscriptionNavKey
import com.khangtm.pokepoke.feature.shop.api.TransactionsNavKey

/** Screen names of `screen_viewed` (backend `docs/api.md` §15.3). */
internal val ShopScreenNameMapper = ScreenNameMapper { key ->
    when (key) {
        SubscriptionNavKey -> ScreenView("subscription")
        TransactionsNavKey -> ScreenView("transactions")
        else -> null
    }
}
