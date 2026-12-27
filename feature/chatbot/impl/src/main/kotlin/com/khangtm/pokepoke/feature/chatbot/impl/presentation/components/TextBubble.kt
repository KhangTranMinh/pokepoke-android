package com.khangtm.pokepoke.feature.chatbot.impl.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.graphemeEnds
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing

/**
 * Text of the bot. With [shownLetters] only that many graphemes are visible; the others keep their place (and are read
 * by TalkBack), so nothing moves while the text appears.
 */
@Composable
internal fun TextBubble(text: String, modifier: Modifier = Modifier, shownLetters: Int? = null) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.large,
    ) {
        Text(
            text = if (shownLetters == null) AnnotatedString(text) else partly(text, shownLetters),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = PokeSpacing.lg, vertical = PokeSpacing.md),
        )
    }
}

private fun partly(text: String, letters: Int): AnnotatedString = buildAnnotatedString {
    append(text)
    val visibleEnd = if (letters <= 0) 0 else graphemeEnds(text).let { it.getOrElse(letters - 1) { text.length } }
    addStyle(SpanStyle(color = Color.Transparent), visibleEnd, text.length)
}
