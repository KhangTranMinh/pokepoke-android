package com.khangtm.pokepoke.feature.chat.impl.presentation

/** [isEnabled]: the `chatbot` flag. [isAtTabRoot]: a tab's own screen is on top, the only place for the button. */
internal data class ChatButtonUiState(val isEnabled: Boolean = false, val isAtTabRoot: Boolean = false)
