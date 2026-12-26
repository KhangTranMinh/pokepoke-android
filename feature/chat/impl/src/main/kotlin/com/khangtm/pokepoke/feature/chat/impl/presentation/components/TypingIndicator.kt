package com.khangtm.pokepoke.feature.chat.impl.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.ui.translation.R

/** Shown while the answer is on its way. */
@Composable
internal fun TypingIndicator(modifier: Modifier = Modifier) {
    TextBubble(stringResource(R.string.chat_typing), modifier)
}
