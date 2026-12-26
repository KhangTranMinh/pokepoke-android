package com.khangtm.pokepoke.feature.chat.impl.presentation

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatAction
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatBubble

/** One row of the conversation, which lives only as long as the screen. */
internal sealed interface ChatItem {
    val id: Int

    data class User(override val id: Int, val text: String, val status: SendStatus) : ChatItem

    data class Bot(
        override val id: Int,
        val bubbles: List<ChatBubble>,
        val suggestions: List<String>,
        val actions: List<ChatAction> = emptyList(),
    ) : ChatItem
}

internal sealed interface SendStatus {
    data object Sending : SendStatus

    data object Sent : SendStatus

    data class Failed(val error: AppError) : SendStatus
}
