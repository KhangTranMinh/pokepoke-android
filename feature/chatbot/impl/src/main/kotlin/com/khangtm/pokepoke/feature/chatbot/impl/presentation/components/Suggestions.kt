package com.khangtm.pokepoke.feature.chatbot.impl.presentation.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.ChatbotUiAction
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing

/** The suggested questions in one row above the input. */
@Composable
internal fun Suggestions(
    suggestions: List<String>,
    enabled: Boolean,
    onAction: (ChatbotUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (suggestions.isEmpty()) return
    // A new set starts at its beginning.
    key(suggestions) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = PokeSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(PokeSpacing.sm),
        ) {
            suggestions.forEach { suggestion ->
                SuggestionChip(
                    onClick = { onAction(ChatbotUiAction.Suggestion(suggestion)) },
                    label = { Text(suggestion) },
                    enabled = enabled,
                )
            }
        }
    }
}
