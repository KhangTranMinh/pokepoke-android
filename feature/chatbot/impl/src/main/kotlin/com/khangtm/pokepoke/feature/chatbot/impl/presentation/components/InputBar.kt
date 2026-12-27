package com.khangtm.pokepoke.feature.chatbot.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.ChatbotUiAction
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.MAX_MESSAGE_LENGTH
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** The counter shows when this many code points are left, or fewer. */
private const val COUNTER_FROM = MAX_MESSAGE_LENGTH - 50

@Composable
internal fun InputBar(
    draft: String,
    length: Int,
    canSend: Boolean,
    onAction: (ChatbotUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isTooLong = length > MAX_MESSAGE_LENGTH
    Column(
        modifier.fillMaxWidth().padding(horizontal = PokeSpacing.lg, vertical = PokeSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(PokeSpacing.xs),
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(PokeSpacing.sm),
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { onAction(ChatbotUiAction.DraftChanged(it)) },
                modifier = Modifier.weight(1f),
                placeholder = { Text(stringResource(R.string.chatbot_input_hint)) },
                isError = isTooLong,
                maxLines = 4,
                shape = MaterialTheme.shapes.extraLarge,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Send,
                ),
                keyboardActions = KeyboardActions(onSend = { onAction(ChatbotUiAction.Send) }),
            )
            FilledIconButton(
                onClick = { onAction(ChatbotUiAction.Send) },
                enabled = canSend,
                // Level with the middle of a one-line field.
                modifier = Modifier.padding(bottom = PokeSpacing.sm),
            ) {
                Icon(PokeIcons.Send, contentDescription = stringResource(R.string.chatbot_send))
            }
        }
        if (length > COUNTER_FROM) {
            val description = stringResource(R.string.chatbot_length, length, MAX_MESSAGE_LENGTH)
            Text(
                text = "$length/$MAX_MESSAGE_LENGTH",
                style = MaterialTheme.typography.labelMedium,
                color = if (isTooLong) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.End).semantics { contentDescription = description },
            )
        }
    }
}
