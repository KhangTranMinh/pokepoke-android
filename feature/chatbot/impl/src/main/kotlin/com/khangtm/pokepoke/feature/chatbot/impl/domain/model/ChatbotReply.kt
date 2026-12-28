package com.khangtm.pokepoke.feature.chatbot.impl.domain.model

/** [context] goes back with the next question; empty when there is none. */
internal data class ChatbotReply(
    val bubbles: List<ChatbotBubble>,
    val suggestions: List<String>,
    val actions: List<ChatbotAction>,
    val context: String,
    val creditBalance: Int,
)
