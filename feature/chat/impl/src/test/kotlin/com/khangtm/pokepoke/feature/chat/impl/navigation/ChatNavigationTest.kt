package com.khangtm.pokepoke.feature.chat.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLink
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.chat.api.ChatNavKey
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import org.junit.Assert.assertEquals
import org.junit.Test

class ChatNavigationTest {

    private fun handle(vararg segments: String) = ChatDeepLinkHandler.handle(DeepLink(segments.toList(), emptyMap()))

    @Test
    fun `the chat deeplink opens it above Home`() {
        assertEquals(NavRequest.ResetTo(listOf(HomeNavKey, ChatNavKey)), handle("chat"))
        assertEquals(null, handle("chat", "1"))
        assertEquals(null, handle("home"))
    }

    @Test
    fun `the screen is named chat and is behind the chatbot flag`() {
        assertEquals(ScreenView("chat"), ChatScreenNameMapper.map(ChatNavKey))
        assertEquals(null, ChatScreenNameMapper.map(HomeNavKey))
        assertEquals(AppFeature.CHATBOT, ChatNavKey.feature)
    }
}
