package com.khangtm.pokepoke.feature.credit.impl.presentation.history

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun CreditHistoryRoute(
    modifier: Modifier = Modifier,
    viewModel: CreditHistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CreditHistoryScreen(state = state, onAction = viewModel::onAction, modifier = modifier)
}
