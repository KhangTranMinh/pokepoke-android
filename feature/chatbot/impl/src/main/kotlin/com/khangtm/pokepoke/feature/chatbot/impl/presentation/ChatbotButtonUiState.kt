package com.khangtm.pokepoke.feature.chatbot.impl.presentation

/** [isEnabled]: the `chatbot` flag. [isAtTabRoot]: a tab's own screen is on top, the only place for the button. */
internal data class ChatbotButtonUiState(val isEnabled: Boolean = false, val isAtTabRoot: Boolean = false)
