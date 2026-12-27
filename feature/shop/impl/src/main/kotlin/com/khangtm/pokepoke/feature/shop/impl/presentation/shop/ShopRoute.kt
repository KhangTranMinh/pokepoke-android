package com.khangtm.pokepoke.feature.shop.impl.presentation.shop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khangtm.pokepoke.feature.shop.impl.presentation.components.CheckoutEffect
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.PaymentUiAction

@Composable
internal fun ShopRoute(viewModel: ShopViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.onAction(ShopUiAction.Resumed)
        onPauseOrDispose {}
    }
    CheckoutEffect(state.payment.checkoutUrl) {
        viewModel.onAction(ShopUiAction.Payment(PaymentUiAction.CheckoutOpened(it)))
    }
    ShopScreen(state, viewModel::onAction)
}
