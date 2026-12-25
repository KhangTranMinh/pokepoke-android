package com.khangtm.pokepoke.feature.credit.impl.navigation

import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.credit.api.CreditHistoryNavKey

/** Screen names of `screen_viewed` (backend `docs/api.md` §15.3). */
internal val CreditScreenNameMapper = ScreenNameMapper { key ->
    when (key) {
        CreditHistoryNavKey -> ScreenView("credit_history")
        else -> null
    }
}
