package com.khangtm.pokepoke.feature.chat.impl.domain.model

/** [context] goes back with the next question; empty when there is none. */
internal data class ChatReply(
    val bubbles: List<ChatBubble>,
    val suggestions: List<String>,
    val actions: List<ChatAction>,
    val context: String,
    val creditBalance: Int,
)
