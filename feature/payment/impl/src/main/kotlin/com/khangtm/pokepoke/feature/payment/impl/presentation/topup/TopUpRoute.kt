package com.khangtm.pokepoke.feature.payment.impl.presentation.topup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khangtm.pokepoke.feature.credit.api.CreditTopUp
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.CheckoutEffect
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.components.PurchaseDialog

/** What the payment feature puts on the Credit page. The effects run while the page is up, whatever is scrolled into view. */
internal object TopUpRoute : CreditTopUp {

    @Composable
    override fun content(): (@Composable () -> Unit)? {
        val viewModel: TopUpViewModel = hiltViewModel()
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        LifecycleResumeEffect(viewModel) {
            viewModel.onAction(TopUpUiAction.Resumed)
            onPauseOrDispose { viewModel.onAction(TopUpUiAction.Paused) }
        }
        CheckoutEffect(state.payment.checkoutUrl) {
            viewModel.onAction(TopUpUiAction.Payment(PaymentUiAction.CheckoutOpened(it)))
        }
        PurchaseDialog(state.payment) { viewModel.onAction(TopUpUiAction.Payment(it)) }
        if (!state.isShown) return null
        return { TopUpSection(state, viewModel::onAction) }
    }
}
