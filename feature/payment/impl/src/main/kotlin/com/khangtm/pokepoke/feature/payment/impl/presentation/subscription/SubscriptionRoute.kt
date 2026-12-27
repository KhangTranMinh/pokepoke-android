package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.CheckoutEffect
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction

@Composable
internal fun SubscriptionRoute(viewModel: SubscriptionViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.onAction(SubscriptionUiAction.Resumed)
        onPauseOrDispose { viewModel.onAction(SubscriptionUiAction.Paused) }
    }
    CheckoutEffect(state.payment.checkoutUrl) {
        viewModel.onAction(SubscriptionUiAction.Payment(PaymentUiAction.CheckoutOpened(it)))
    }
    SubscriptionScreen(state, viewModel::onAction, remember { SnackbarHostState() })
}
