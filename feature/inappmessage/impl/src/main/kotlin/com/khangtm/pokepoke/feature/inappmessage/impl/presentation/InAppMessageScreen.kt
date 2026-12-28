package com.khangtm.pokepoke.feature.inappmessage.impl.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessageTemplate
import com.khangtm.pokepoke.feature.inappmessage.impl.presentation.components.InAppMessageCard
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing

/**
 * A `popup` is a dialog: it takes the focus, and back closes it. A `banner` lies at the top and leaves the screen under
 * it usable. [image] draws the picture of a message.
 */
@Composable
internal fun InAppMessageScreen(
    state: InAppMessageUiState,
    onAction: (InAppMessageUiAction) -> Unit,
    image: @Composable (url: String, modifier: Modifier) -> Unit,
) {
    val prepared = state.message ?: return
    val message = prepared.message
    val card: @Composable (Modifier) -> Unit = { modifier ->
        InAppMessageCard(
            prepared = prepared,
            onClick = { onAction(InAppMessageUiAction.Clicked) },
            onDismiss = { onAction(InAppMessageUiAction.Dismissed) },
            image = image,
            modifier = modifier,
        )
    }
    when (message.template) {
        InAppMessageTemplate.POPUP -> Dialog(
            onDismissRequest = { onAction(InAppMessageUiAction.Dismissed) },
            // Only the two buttons and back close it: a stray tap must not.
            properties = DialogProperties(dismissOnClickOutside = false),
        ) {
            card(Modifier.semantics { paneTitle = message.title })
        }
        InAppMessageTemplate.BANNER -> Box(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter,
        ) {
            card(Modifier.padding(PokeSpacing.md).semantics { liveRegion = LiveRegionMode.Polite })
        }
    }
}
