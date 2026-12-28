package com.khangtm.pokepoke.feature.chatbot.impl.presentation

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotAction
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotBubble

/** One row of the conversation, which lives only as long as the screen. */
internal sealed interface ChatbotItem {
    val id: Int

    data class User(override val id: Int, val text: String, val status: SendStatus) : ChatbotItem

    data class Bot(
        override val id: Int,
        val bubbles: List<ChatbotBubble>,
        val suggestions: List<String>,
        val actions: List<ChatbotAction> = emptyList(),
    ) : ChatbotItem
}

internal sealed interface SendStatus {
    data object Sending : SendStatus

    data object Sent : SendStatus

    data class Failed(val error: AppError) : SendStatus
}
