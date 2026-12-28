package com.khangtm.pokepoke.feature.chatbot.impl.presentation


/**
 * How far the newest answer has appeared: bubbles before [bubble] are complete, the one at [bubble] shows its first
 * [letters] graphemes (a bubble without typed text is simply there) and the ones after it are not shown yet.
 */
internal data class Reveal(val itemId: Int, val bubble: Int, val letters: Int)
