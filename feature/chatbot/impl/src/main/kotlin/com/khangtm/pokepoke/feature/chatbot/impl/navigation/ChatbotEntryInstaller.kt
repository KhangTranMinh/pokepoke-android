package com.khangtm.pokepoke.feature.chatbot.impl.navigation

import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.feature.chatbot.api.ChatbotNavKey
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.ChatbotRoute

internal val ChatbotEntryInstaller = EntryProviderInstaller { scope ->
    scope.entry<ChatbotNavKey> { ChatbotRoute() }
}
