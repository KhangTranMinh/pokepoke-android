package com.khangtm.pokepoke.feature.appearance.impl.presentation.avatarpicker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Covers the appearance screen; [onPick] null = no avatar. */
@Composable
internal fun AvatarPickerRoute(
    onPick: (Int?) -> Unit,
    onClose: () -> Unit,
    viewModel: AvatarPickerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // The next opening starts from the list again.
    val leave = { viewModel.onAction(AvatarPickerUiAction.ClearSearch) }
    AvatarPickerScreen(
        state = state,
        onAction = viewModel::onAction,
        onPick = {
            leave()
            onPick(it)
        },
        onClose = {
            leave()
            onClose()
        },
    )
}
