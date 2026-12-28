package com.khangtm.pokepoke.feature.chatbot.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLink
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.chatbot.api.ChatbotNavKey
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import org.junit.Assert.assertEquals
import org.junit.Test

class ChatbotNavigationTest {

    private fun handle(vararg segments: String) = ChatbotDeepLinkHandler.handle(DeepLink(segments.toList(), emptyMap()))

    @Test
    fun `the chatbot deeplink opens it above Home`() {
        assertEquals(NavRequest.ResetTo(listOf(HomeNavKey, ChatbotNavKey)), handle("chatbot"))
        assertEquals(null, handle("chatbot", "1"))
        assertEquals(null, handle("home"))
    }

    @Test
    fun `the screen is named chatbot and is behind the chatbot flag`() {
        assertEquals(ScreenView("chatbot"), ChatbotScreenNameMapper.map(ChatbotNavKey))
        assertEquals(null, ChatbotScreenNameMapper.map(HomeNavKey))
        assertEquals(AppFeature.CHATBOT, ChatbotNavKey.feature)
    }
}
