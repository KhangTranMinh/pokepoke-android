package com.khangtm.pokepoke.feature.appearance.impl.presentation.appearance

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khangtm.pokepoke.feature.appearance.impl.presentation.avatarpicker.AvatarPickerRoute

@Composable
internal fun AppearanceRoute(viewModel: AppearanceViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onAction(AppearanceUiAction.Shown) }
    if (state.isPicking) {
        AvatarPickerRoute(
            onPick = { viewModel.onAction(AppearanceUiAction.PickAvatar(it)) },
            onClose = { viewModel.onAction(AppearanceUiAction.ClosePicker) },
        )
    } else {
        AppearanceScreen(state, viewModel::onAction, remember { SnackbarHostState() })
    }
}
