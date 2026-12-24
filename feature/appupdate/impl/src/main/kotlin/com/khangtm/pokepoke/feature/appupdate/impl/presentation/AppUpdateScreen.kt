package com.khangtm.pokepoke.feature.appupdate.impl.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.ui.common.EmptyState
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.designsystem.PokeTextButton
import com.khangtm.pokepoke.ui.translation.R

/**
 * When an update is required, [content] is not composed at all, so nothing of the app (dialogs included) can be
 * reached and there is nothing to dismiss; Back leaves the app.
 */
@Composable
internal fun AppUpdateScreen(
    state: AppUpdateUiState,
    onAction: (AppUpdateUiAction) -> Unit,
    onUpdate: (String) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val url = state.updateUrl
    if (state.isRequired) {
        Surface(modifier.fillMaxSize()) {
            EmptyState(
                title = stringResource(R.string.app_update_required_title),
                message = stringResource(R.string.app_update_required_message),
                icon = PokeIcons.Info,
                actionText = url?.let { stringResource(R.string.app_update_button) },
                onAction = url?.let { { onUpdate(it) } },
            )
        }
        return
    }
    val showBanner = state.availableVersion != null
    Column(modifier.fillMaxSize()) {
        if (showBanner) {
            UpdateBanner(
                onUpdate = url?.let { { onUpdate(it) } },
                onDismiss = { onAction(AppUpdateUiAction.DismissBanner) },
            )
        }
        // The banner already covers the status bar, so the screens below must not pad for it again.
        val insets = if (showBanner) {
            Modifier.consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
        } else {
            Modifier
        }
        Box(Modifier.weight(1f).then(insets)) { content() }
    }
}

@Composable
private fun UpdateBanner(onUpdate: (() -> Unit)?, onDismiss: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.secondaryContainer) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(start = PokeSpacing.lg, end = PokeSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.app_update_available),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f).padding(vertical = PokeSpacing.sm),
            )
            if (onUpdate != null) {
                PokeTextButton(text = stringResource(R.string.app_update_button), onClick = onUpdate)
            }
            IconButton(onClick = onDismiss) {
                Icon(PokeIcons.Close, contentDescription = stringResource(R.string.app_update_dismiss))
            }
        }
    }
}
