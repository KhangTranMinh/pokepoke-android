package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun CrossPlatformDemoRoute(viewModel: CrossPlatformDemoViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CrossPlatformDemoScreen(state, viewModel.hostApi, viewModel::onAction)
}
