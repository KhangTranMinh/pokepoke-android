package com.khangtm.pokepoke.feature.inapp.impl.presentation

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage

@Composable
internal fun InAppRoute(viewModel: InAppViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onAction(InAppUiAction.Foreground) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        // A rotation or a language change stops the activity too, but the app stays open.
        if (activity?.isChangingConfigurations != true) viewModel.onAction(InAppUiAction.Background)
    }
    val isFocused = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(isFocused) { viewModel.onAction(InAppUiAction.WindowFocus(isFocused)) }

    InAppScreen(state, viewModel::onAction) { url, modifier ->
        // Decorative: the text says it all.
        AsyncImage(model = url, contentDescription = null, contentScale = ContentScale.Fit, modifier = modifier)
    }
}
