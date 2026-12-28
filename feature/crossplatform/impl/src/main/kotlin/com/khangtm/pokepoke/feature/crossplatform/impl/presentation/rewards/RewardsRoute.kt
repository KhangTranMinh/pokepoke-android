package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.rewards

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khangtm.pokepoke.feature.crossplatform.api.RewardsNavKey

@Composable
internal fun RewardsRoute(
    key: RewardsNavKey,
    showBadge: Boolean,
    viewModel: RewardsViewModel = hiltViewModel<RewardsViewModel, RewardsViewModel.Factory> { it.create(key) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    RewardsScreen(state, viewModel.hostApi, viewModel::onAction, snackbarHostState, showBadge)
}
