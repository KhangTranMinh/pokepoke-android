package com.khangtm.pokepoke.feature.appupdate.impl.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.appupdate.impl.presentation.components.UpdateBanner
import com.khangtm.pokepoke.ui.designsystem.component.state.EmptyState
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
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
