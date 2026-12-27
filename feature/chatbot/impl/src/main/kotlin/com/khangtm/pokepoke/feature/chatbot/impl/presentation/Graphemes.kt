package com.khangtm.pokepoke.feature.chatbot.impl.presentation

import java.text.BreakIterator

/**
 * Where each grapheme of [text] ends: what a reader sees as one letter (a Vietnamese letter with its marks, an emoji
 * made of several code points) is never cut.
 */
internal fun graphemeEnds(text: String): List<Int> {
    val boundaries = BreakIterator.getCharacterInstance().apply { setText(text) }
    boundaries.first()
    return generateSequence { boundaries.next().takeIf { it != BreakIterator.DONE } }.toList()
}
