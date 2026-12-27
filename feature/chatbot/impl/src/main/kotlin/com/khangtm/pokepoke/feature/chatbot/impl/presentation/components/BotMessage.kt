package com.khangtm.pokepoke.feature.chatbot.impl.presentation.components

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
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotAction
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotBubble
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.ChatbotItem
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.ChatbotUiAction
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.Reveal
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** One answer, on the left: its bubbles, then the buttons of the [actions] that lead somewhere. */
@Composable
internal fun BotMessage(
    item: ChatbotItem.Bot,
    actions: List<ChatbotAction>,
    isLatestAnswer: Boolean,
    reveal: Reveal?,
    onAction: (ChatbotUiAction) -> Unit,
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
                    onOpen = { if (visible) onAction(ChatbotUiAction.OpenPokemon(it)) },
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
private fun Buttons(actions: List<ChatbotAction>, askAgain: Boolean, visible: Boolean, onAction: (ChatbotUiAction) -> Unit) {
    Column(Modifier.alpha(if (visible) 1f else 0f), verticalArrangement = Arrangement.spacedBy(PokeSpacing.sm)) {
        actions.forEach { action ->
            Button(onClick = { if (visible) onAction(ChatbotUiAction.Open(action)) }) {
                Text(stringResource(action.label()))
            }
        }
        if (askAgain) {
            OutlinedButton(onClick = { if (visible) onAction(ChatbotUiAction.AskAgain) }) {
                Text(stringResource(R.string.chatbot_ask_again))
            }
        }
    }
}

/**
 * TalkBack reads the newest answer once, whole: its text is all there from the start, whatever is visible. A bubble of
 * pictures and numbers is read as the text the server sends for it.
 */
private fun Modifier.announced(bubble: ChatbotBubble): Modifier = semantics {
    liveRegion = LiveRegionMode.Polite
    if (!bubble.isText && bubble.description.isNotBlank()) contentDescription = bubble.description
}

private val ChatbotBubble.isText: Boolean get() = this is ChatbotBubble.Text || this is ChatbotBubble.Unknown

@Composable
private fun BubbleContent(bubble: ChatbotBubble, shownLetters: Int?, onOpen: (Int) -> Unit) {
    when (bubble) {
        is ChatbotBubble.Text -> TextBubble(bubble.text, shownLetters = shownLetters)
        is ChatbotBubble.Unknown -> TextBubble(bubble.fallbackText, shownLetters = shownLetters)
        is ChatbotBubble.Image -> ImageBubble(bubble, onOpen)
        is ChatbotBubble.PokemonCard -> PokemonCardBubble(bubble, onOpen)
        is ChatbotBubble.PokemonList -> PokemonListBubble(bubble, onOpen)
        is ChatbotBubble.Stats -> StatsBubble(bubble, onOpen)
        is ChatbotBubble.EvolutionChain -> EvolutionBubble(bubble, onOpen)
        is ChatbotBubble.Compare -> CompareBubble(bubble, onOpen)
    }
}

private fun ChatbotAction.label(): Int = when (this) {
    ChatbotAction.OPEN_QUIZ -> R.string.chatbot_play_quiz
    ChatbotAction.OPEN_TOPUP -> R.string.chatbot_topup
}
