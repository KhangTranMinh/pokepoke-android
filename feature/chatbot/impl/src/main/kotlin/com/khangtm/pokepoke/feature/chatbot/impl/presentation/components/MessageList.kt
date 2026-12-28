package com.khangtm.pokepoke.feature.chatbot.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.ChatbotItem
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.ChatbotUiAction
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.ChatbotUiState
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.SendStatus
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R
import kotlinx.coroutines.launch

@Composable
internal fun MessageList(state: ChatbotUiState, onAction: (ChatbotUiAction) -> Unit, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    ShowNewest(state, listState)
    val scope = rememberCoroutineScope()
    // Saved, so a rotation to a lower window counts as shrinking too.
    var height by rememberSaveable { mutableIntStateOf(0) }
    val keyboard = WindowInsets.ime
    val density = LocalDensity.current
    val lastId = state.items.lastOrNull()?.id

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize().onSizeChanged { size ->
            // The keyboard took room from below: what was at the bottom stays at the bottom.
            val lost = height - size.height
            height = size.height
            // Only for the keyboard: opening a Pokémon also makes the chatbot shorter for a moment (the navigation
            // bar of that screen), and must leave the list where it is.
            if (lost > 0 && keyboard.getBottom(density) > 0) {
                // Not while a new message is being scrolled to: that would be cut short.
                scope.launch { if (!listState.isScrollInProgress) listState.scroll { scrollBy(lost.toFloat()) } }
            }
        },
        contentPadding = PaddingValues(PokeSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(PokeSpacing.md),
    ) {
        item(key = "cost") {
            Text(
                text = stringResource(R.string.chatbot_cost, state.creditCost),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        items(state.items, key = { it.id }) { item ->
            when (item) {
                is ChatbotItem.User -> UserMessage(item, onRetry = { onAction(ChatbotUiAction.Retry) })
                is ChatbotItem.Bot -> BotMessage(
                    item = item,
                    actions = item.actions.filter { it in state.availableActions },
                    // Only the latest answer can ask its question again, and only it is read out.
                    isLatestAnswer = item.id == lastId && state.items.size > 1,
                    reveal = state.reveal?.takeIf { it.itemId == item.id },
                    onAction = onAction,
                )
            }
        }
        if (state.isSending) item(key = "typing") { TypingIndicator() }
    }
}

/**
 * A new answer is shown from its question down, so it is read from the top; anything else new is at the bottom. Scrolls
 * once per change: coming back to the screen or rotating leaves the list where the user had it.
 */
@Composable
private fun ShowNewest(state: ChatbotUiState, listState: LazyListState) {
    val last = state.items.lastOrNull()
    val failed = (last as? ChatbotItem.User)?.status is SendStatus.Failed
    val change = "${last?.id}:${state.isSending}:$failed"
    var shown by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(change) {
        if (change == shown) return@LaunchedEffect
        shown = change
        // The greeting stays at the top.
        if (state.items.size <= 1) return@LaunchedEffect
        val isAnswer = last is ChatbotItem.Bot && state.items[state.items.lastIndex - 1] is ChatbotItem.User
        // The list starts with the price line, so item i of the conversation is row i + 1.
        val row = if (isAnswer) state.items.lastIndex else state.items.size + if (state.isSending) 1 else 0
        listState.animateScrollToItem(row)
    }
}
