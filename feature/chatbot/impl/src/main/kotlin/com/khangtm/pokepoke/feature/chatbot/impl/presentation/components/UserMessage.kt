package com.khangtm.pokepoke.feature.chatbot.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.ChatbotItem
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.SendStatus
import com.khangtm.pokepoke.ui.designsystem.component.PokeTextButton
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.state.asString
import com.khangtm.pokepoke.ui.state.messageText
import com.khangtm.pokepoke.ui.translation.R

/** A question, on the right; one that was not sent says why and can be sent again. */
@Composable
internal fun UserMessage(item: ChatbotItem.User, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(start = PokeSpacing.xxl),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(PokeSpacing.xs),
    ) {
        val description = stringResource(R.string.chatbot_you, item.text)
        Surface(color = MaterialTheme.colorScheme.primary, shape = MaterialTheme.shapes.large) {
            Text(
                text = item.text,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .padding(horizontal = PokeSpacing.lg, vertical = PokeSpacing.md)
                    .semantics { contentDescription = description },
            )
        }
        val status = item.status
        if (status is SendStatus.Failed) {
            Text(
                text = stringResource(R.string.chatbot_not_sent),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            Text(
                text = status.error.messageText().asString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
            )
            PokeTextButton(text = stringResource(R.string.ui_retry), onClick = onRetry)
        }
    }
}
