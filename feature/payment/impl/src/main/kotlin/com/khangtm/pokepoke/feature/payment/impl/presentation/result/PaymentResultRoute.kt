package com.khangtm.pokepoke.feature.payment.impl.presentation.result

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun PaymentResultRoute(viewModel: PaymentResultViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isFocused = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(isFocused) { viewModel.onAction(PaymentResultUiAction.WindowFocus(isFocused)) }
    PaymentResultScreen(state, viewModel::onAction)
}
