package com.khangtm.pokepoke.feature.chatbot.impl.presentation

import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotAction

internal sealed interface ChatbotUiAction {
    data object Back : ChatbotUiAction

    data object ReloadIntro : ChatbotUiAction

    data class DraftChanged(val text: String) : ChatbotUiAction

    data object Send : ChatbotUiAction

    /** A suggestion is sent as if typed; the draft stays. */
    data class Suggestion(val text: String) : ChatbotUiAction

    /** Sends the failed question again. */
    data object Retry : ChatbotUiAction

    /** After an answer with actions (out of credit): the same question once more. */
    data object AskAgain : ChatbotUiAction

    data class Open(val action: ChatbotAction) : ChatbotUiAction

    /** A Pokémon inside a bubble was tapped. */
    data class OpenPokemon(val id: Int) : ChatbotUiAction

    /** False while the system asks for reduced motion: answers then appear at once. */
    data class AnimationsAllowed(val allowed: Boolean) : ChatbotUiAction
}
