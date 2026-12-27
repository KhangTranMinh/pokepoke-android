package com.khangtm.pokepoke.feature.payment.impl.navigation

import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.payment.api.SubscriptionNavKey
import com.khangtm.pokepoke.feature.payment.api.TransactionsNavKey

/** Screen names of `screen_viewed` (backend `docs/api.md` §15.3). */
internal val PaymentScreenNameMapper = ScreenNameMapper { key ->
    when (key) {
        SubscriptionNavKey -> ScreenView("subscription")
        TransactionsNavKey -> ScreenView("transactions")
        else -> null
    }
}
