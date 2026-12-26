package com.khangtm.pokepoke.feature.chat.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.deeplink.DeepLinkPattern
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.chat.api.ChatNavKey
import com.khangtm.pokepoke.feature.home.api.HomeNavKey

private val ChatPattern = DeepLinkPattern("chat")

/** `pokepoke://chat` opens the chat above Home; login and the flag are up to the interceptors. */
internal val ChatDeepLinkHandler = DeepLinkHandler { link ->
    ChatPattern.match(link)?.let { NavRequest.ResetTo(listOf(HomeNavKey, ChatNavKey)) }
}
