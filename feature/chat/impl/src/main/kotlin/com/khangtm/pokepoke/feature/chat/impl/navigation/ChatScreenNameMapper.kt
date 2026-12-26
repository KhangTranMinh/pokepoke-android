package com.khangtm.pokepoke.feature.chat.impl.navigation

import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.chat.api.ChatNavKey

/** Screen names of `screen_viewed` (backend `docs/api.md` §15.3). */
internal val ChatScreenNameMapper = ScreenNameMapper { key ->
    when (key) {
        ChatNavKey -> ScreenView("chat")
        else -> null
    }
}
