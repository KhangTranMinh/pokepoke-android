package com.khangtm.pokepoke.feature.chatbot.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.deeplink.DeepLinkPattern
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.chatbot.api.ChatbotNavKey
import com.khangtm.pokepoke.feature.home.api.HomeNavKey

private val ChatbotPattern = DeepLinkPattern("chatbot")

/** `pokepoke://chatbot` opens the chatbot above Home; login and the flag are up to the interceptors. */
internal val ChatbotDeepLinkHandler = DeepLinkHandler { link ->
    ChatbotPattern.match(link)?.let { NavRequest.ResetTo(listOf(HomeNavKey, ChatbotNavKey)) }
}
