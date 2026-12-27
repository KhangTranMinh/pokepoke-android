package com.khangtm.pokepoke.feature.chat.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatAction
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatBubble
import com.khangtm.pokepoke.feature.chat.impl.presentation.ChatItem
import com.khangtm.pokepoke.feature.chat.impl.presentation.ChatUiAction
import com.khangtm.pokepoke.feature.chat.impl.presentation.Reveal
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** One answer, on the left: its bubbles, then the buttons of the [actions] that lead somewhere. */
@Composable
internal fun BotMessage(
    item: ChatItem.Bot,
    actions: List<ChatAction>,
    isLatestAnswer: Boolean,
    reveal: Reveal?,
    onAction: (ChatUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(PokeSpacing.sm),
    ) {
        // Everything has its final size from the start and is only made visible, so the list never jumps.
        item.bubbles.forEachIndexed { index, bubble ->
            val visible = reveal == null || index <= reveal.bubble
            val announced = if (isLatestAnswer) Modifier.announced(bubble) else Modifier
            // Text stops short of the right edge; pictures and tables need the whole width.
            val indent = if (bubble.isText) PokeSpacing.xxl else 0.dp
            Box(Modifier.padding(end = indent).alpha(if (visible) 1f else 0f).then(announced)) {
                BubbleContent(
                    bubble = bubble,
                    shownLetters = reveal?.letters?.takeIf { index == reveal.bubble },
                    onOpen = { if (visible) onAction(ChatUiAction.OpenPokemon(it)) },
                )
            }
        }
        val askAgain = isLatestAnswer && item.actions.isNotEmpty()
        if (actions.isNotEmpty() || askAgain) {
            Buttons(actions, askAgain, visible = reveal == null, onAction = onAction)
        }
    }
}

/** They appear when the answer is complete; their room is there before. */
@Composable
private fun Buttons(actions: List<ChatAction>, askAgain: Boolean, visible: Boolean, onAction: (ChatUiAction) -> Unit) {
    Column(Modifier.alpha(if (visible) 1f else 0f), verticalArrangement = Arrangement.spacedBy(PokeSpacing.sm)) {
        actions.forEach { action ->
            Button(onClick = { if (visible) onAction(ChatUiAction.Open(action)) }) {
                Text(stringResource(action.label()))
            }
        }
        if (askAgain) {
            OutlinedButton(onClick = { if (visible) onAction(ChatUiAction.AskAgain) }) {
                Text(stringResource(R.string.chat_ask_again))
            }
        }
    }
}

/**
 * TalkBack reads the newest answer once, whole: its text is all there from the start, whatever is visible. A bubble of
 * pictures and numbers is read as the text the server sends for it.
 */
private fun Modifier.announced(bubble: ChatBubble): Modifier = semantics {
    liveRegion = LiveRegionMode.Polite
    if (!bubble.isText && bubble.description.isNotBlank()) contentDescription = bubble.description
}

private val ChatBubble.isText: Boolean get() = this is ChatBubble.Text || this is ChatBubble.Unknown

@Composable
private fun BubbleContent(bubble: ChatBubble, shownLetters: Int?, onOpen: (Int) -> Unit) {
    when (bubble) {
        is ChatBubble.Text -> TextBubble(bubble.text, shownLetters = shownLetters)
        is ChatBubble.Unknown -> TextBubble(bubble.fallbackText, shownLetters = shownLetters)
        is ChatBubble.Image -> ImageBubble(bubble, onOpen)
        is ChatBubble.PokemonCard -> PokemonCardBubble(bubble, onOpen)
        is ChatBubble.PokemonList -> PokemonListBubble(bubble, onOpen)
        is ChatBubble.Stats -> StatsBubble(bubble, onOpen)
        is ChatBubble.EvolutionChain -> EvolutionBubble(bubble, onOpen)
        is ChatBubble.Compare -> CompareBubble(bubble, onOpen)
    }
}

private fun ChatAction.label(): Int = when (this) {
    ChatAction.OPEN_QUIZ -> R.string.chat_play_quiz
    ChatAction.OPEN_TOPUP -> R.string.chat_topup
}
