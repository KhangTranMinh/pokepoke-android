package com.khangtm.pokepoke.feature.chat.impl.domain.model

/** One piece of an answer (backend `docs/api.md` §17.3). */
internal sealed interface ChatBubble {
    data class Text(val text: String) : ChatBubble

    /** A type this version cannot draw, or a bubble that did not decode: shown as the text the server sent for that. */
    data class Unknown(val fallbackText: String) : ChatBubble
}
