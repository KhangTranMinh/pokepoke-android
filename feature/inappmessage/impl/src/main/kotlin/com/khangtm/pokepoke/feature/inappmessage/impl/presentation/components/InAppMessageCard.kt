package com.khangtm.pokepoke.feature.inappmessage.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessageTemplate
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.PreparedInAppMessage
import com.khangtm.pokepoke.ui.designsystem.component.PokePrimaryButton
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** Title, close, picture, text and the button; scrolls when the screen is too low for them (large fonts). */
@Composable
internal fun InAppMessageCard(
    prepared: PreparedInAppMessage,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
    image: @Composable (url: String, modifier: Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    val message = prepared.message
    Surface(
        modifier = modifier.widthIn(max = MaxWidth).fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = Elevation,
    ) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(PokeSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(PokeSpacing.md),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(PokeSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    message.title,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                IconButton(onClick = onDismiss) {
                    Icon(PokeIcons.Close, contentDescription = stringResource(R.string.inappmessage_close))
                }
            }
            val url = message.imageUrl
            if (prepared.hasImage && url != null) {
                val height = if (message.template == InAppMessageTemplate.POPUP) PopupImageHeight else BannerImageHeight
                image(url, Modifier.fillMaxWidth().height(height))
            }
            if (message.body.isNotEmpty()) Text(message.body, style = MaterialTheme.typography.bodyLarge)
            PokePrimaryButton(message.buttonText, onClick = onClick, modifier = Modifier.fillMaxWidth())
        }
    }
}

private val MaxWidth = 420.dp
private val PopupImageHeight = 180.dp
private val BannerImageHeight = 96.dp
private val Elevation = 8.dp
