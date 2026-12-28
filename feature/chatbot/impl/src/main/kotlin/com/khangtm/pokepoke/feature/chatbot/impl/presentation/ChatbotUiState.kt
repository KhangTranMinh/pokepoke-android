package com.khangtm.pokepoke.feature.chatbot.impl.presentation

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotAction

/** The limit of the server, in code points after trimming (backend `docs/api.md` §17.2). */
internal const val MAX_MESSAGE_LENGTH = 200

/** [balance] is null while unknown or while the `credit_balance` flag is off. */
internal data class ChatbotUiState(
    val intro: IntroState = IntroState.Loading,
    val items: List<ChatbotItem> = emptyList(),
    val draft: String = "",
    /** The price of one answered question, from the intro. */
    val creditCost: Int = 0,
    val balance: Int? = null,
    /** The action buttons that lead somewhere now; the others of an answer are not drawn. */
    val availableActions: Set<ChatbotAction> = emptySet(),
    /** Set while the newest answer is appearing; null when everything is complete. */
    val reveal: Reveal? = null,
) {
    /** The suggestions of the latest answer. */
    val suggestions: List<String>
        get() = (items.lastOrNull { it is ChatbotItem.Bot } as ChatbotItem.Bot?)?.suggestions.orEmpty()

    /** One question at a time. */
    val isSending: Boolean get() = items.any { it is ChatbotItem.User && it.status == SendStatus.Sending }

    val draftLength: Int get() = draft.trim().let { it.codePointCount(0, it.length) }

    val canSend: Boolean
        get() = intro == IntroState.Ready && !isSending && draftLength in 1..MAX_MESSAGE_LENGTH
}

internal sealed interface IntroState {
    data object Loading : IntroState

    data class Error(val error: AppError) : IntroState

    data object Ready : IntroState
}
