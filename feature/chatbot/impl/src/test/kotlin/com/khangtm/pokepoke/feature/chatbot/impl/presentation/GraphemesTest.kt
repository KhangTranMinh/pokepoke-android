package com.khangtm.pokepoke.feature.chatbot.impl.presentation

import org.junit.Assert.assertEquals
import org.junit.Test

class GraphemesTest {

    private fun letters(text: String): List<String> =
        (listOf(0) + graphemeEnds(text)).zipWithNext { start, end -> text.substring(start, end) }

    @Test
    fun `a Vietnamese letter keeps its marks, however it is encoded`() {
        assertEquals(listOf("t", "i", "ế", "n"), letters("tiến"))
        assertEquals(listOf("t", "i", "e\u0302\u0301", "n"), letters("tie\u0302\u0301n"))
    }

    @Test
    fun `an emoji of two code units is one letter`() {
        assertEquals(listOf("a", "\uD83D\uDD25", "b"), letters("a\uD83D\uDD25b"))
    }

    @Test
    fun `nothing has no letters`() {
        assertEquals(emptyList<String>(), letters(""))
    }
}
