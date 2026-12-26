package com.khangtm.pokepoke.feature.chat.impl.domain.model

internal data class ChatIntro(
    val bubbles: List<ChatBubble>,
    val suggestions: List<String>,
    val creditCost: Int,
    val creditBalance: Int,
)
