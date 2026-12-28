package com.khangtm.pokepoke.feature.chatbot.impl.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.components.InputBar
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.components.MessageList
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.components.Suggestions
import com.khangtm.pokepoke.ui.designsystem.component.PokeTopAppBar
import com.khangtm.pokepoke.ui.designsystem.component.state.ErrorState
import com.khangtm.pokepoke.ui.designsystem.component.state.LoadingState
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun ChatbotScreen(
    state: ChatbotUiState,
    onAction: (ChatbotUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PokeTopAppBar(
                title = stringResource(R.string.chatbot_title),
                onBack = { onAction(ChatbotUiAction.Back) },
                actions = {
                    if (state.balance != null) {
                        Text(
                            text = stringResource(R.string.chatbot_balance, state.balance),
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(end = PokeSpacing.lg),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            when (val intro = state.intro) {
                IntroState.Loading -> LoadingState()
                is IntroState.Error ->
                    ErrorState(error = intro.error, onRetry = { onAction(ChatbotUiAction.ReloadIntro) })
                IntroState.Ready -> Column(Modifier.widthIn(max = PokeSizes.maxContentWidth).fillMaxSize()) {
                    MessageList(state, onAction, Modifier.weight(1f))
                    Suggestions(state.suggestions, enabled = !state.isSending, onAction = onAction)
                    InputBar(state.draft, state.draftLength, state.canSend, onAction)
                }
            }
        }
    }
}
