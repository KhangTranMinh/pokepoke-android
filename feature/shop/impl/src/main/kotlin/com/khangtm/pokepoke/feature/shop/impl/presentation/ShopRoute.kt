package com.khangtm.pokepoke.feature.shop.impl.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khangtm.pokepoke.feature.shop.impl.presentation.components.openCheckout

@Composable
internal fun ShopRoute(viewModel: ShopViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LifecycleResumeEffect(viewModel) {
        viewModel.onAction(ShopUiAction.Resumed)
        onPauseOrDispose {}
    }
    LaunchedEffect(state.checkoutUrl) {
        state.checkoutUrl?.let { viewModel.onAction(ShopUiAction.CheckoutOpened(openCheckout(context, it))) }
    }
    ShopScreen(state, viewModel::onAction)
}
