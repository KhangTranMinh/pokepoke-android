package com.khangtm.pokepoke.feature.chat.impl.presentation

import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatAction

internal sealed interface ChatUiAction {
    data object Back : ChatUiAction

    data object ReloadIntro : ChatUiAction

    data class DraftChanged(val text: String) : ChatUiAction

    data object Send : ChatUiAction

    /** A suggestion is sent as if typed; the draft stays. */
    data class Suggestion(val text: String) : ChatUiAction

    /** Sends the failed question again. */
    data object Retry : ChatUiAction

    /** After an answer with actions (out of credit): the same question once more. */
    data object AskAgain : ChatUiAction

    data class Open(val action: ChatAction) : ChatUiAction
}
