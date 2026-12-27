package com.khangtm.pokepoke.feature.chatbot.impl.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** The size of a Material floating action button. */
private val ButtonSize = 56.dp

/**
 * The floating chatbot button with its margin. Its room is kept while it is not [isShown] (another screen on top, keyboard
 * open), so the lists under it do not move when it comes back.
 */
@Composable
internal fun ChatbotButton(isShown: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.padding(end = PokeSpacing.lg, bottom = PokeSpacing.lg).size(ButtonSize)) {
        if (isShown) {
            FloatingActionButton(onClick = onClick) {
                Icon(PokeIcons.ChatBot, contentDescription = stringResource(R.string.chatbot_open))
            }
        }
    }
}
