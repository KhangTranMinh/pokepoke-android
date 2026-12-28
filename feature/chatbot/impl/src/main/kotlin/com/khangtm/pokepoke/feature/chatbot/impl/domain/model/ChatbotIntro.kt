package com.khangtm.pokepoke.feature.chatbot.impl.domain.model

internal data class ChatbotIntro(
    val bubbles: List<ChatbotBubble>,
    val suggestions: List<String>,
    val creditCost: Int,
    val creditBalance: Int,
)
