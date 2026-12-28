package com.khangtm.pokepoke.feature.chatbot.impl.navigation

import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.chatbot.api.ChatbotNavKey

/** Screen names of `screen_viewed` (backend `docs/api.md` §15.3). */
internal val ChatbotScreenNameMapper = ScreenNameMapper { key ->
    when (key) {
        ChatbotNavKey -> ScreenView("chatbot")
        else -> null
    }
}
