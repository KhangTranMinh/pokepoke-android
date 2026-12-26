package com.khangtm.pokepoke.feature.chat.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatAction
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatBubble
import com.khangtm.pokepoke.feature.chat.impl.presentation.ChatItem
import com.khangtm.pokepoke.feature.chat.impl.presentation.ChatUiAction
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** One answer, on the left: its bubbles, then the buttons of the [actions] that lead somewhere. */
@Composable
internal fun BotMessage(
    item: ChatItem.Bot,
    actions: List<ChatAction>,
    isLatestAnswer: Boolean,
    onAction: (ChatUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(end = PokeSpacing.xxl),
        verticalArrangement = Arrangement.spacedBy(PokeSpacing.sm),
    ) {
        item.bubbles.forEach { bubble ->
            val announced = if (isLatestAnswer) {
                Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            } else {
                Modifier
            }
            when (bubble) {
                is ChatBubble.Text -> TextBubble(bubble.text, announced)
                is ChatBubble.Unknown -> TextBubble(bubble.fallbackText, announced)
            }
        }
        actions.forEach { action ->
            Button(onClick = { onAction(ChatUiAction.Open(action)) }) { Text(stringResource(action.label())) }
        }
        if (isLatestAnswer && item.actions.isNotEmpty()) {
            OutlinedButton(onClick = { onAction(ChatUiAction.AskAgain) }) {
                Text(stringResource(R.string.chat_ask_again))
            }
        }
    }
}

private fun ChatAction.label(): Int = when (this) {
    ChatAction.OPEN_QUIZ -> R.string.chat_play_quiz
    ChatAction.OPEN_TOPUP -> R.string.chat_topup
}
