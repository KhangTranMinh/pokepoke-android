package com.khangtm.pokepoke.feature.shop.impl.presentation.payment.components

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.PaymentUiState
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.PurchaseFailure
import com.khangtm.pokepoke.ui.common.asString
import com.khangtm.pokepoke.ui.common.messageText
import com.khangtm.pokepoke.ui.designsystem.PokeSecondaryButton
import com.khangtm.pokepoke.ui.translation.R

/** How the last payment ended, the one still pending, and the press that got none; both screens of the Shop. */
internal fun LazyListScope.paymentSections(state: PaymentUiState, onAction: (PaymentUiAction) -> Unit) {
    state.progress.result?.let { item(key = "result") { PaymentResult(it, onAction) } }
    if (state.progress.pending != null) {
        item(key = "pending") { PendingPaymentStatus(state, onAction) }
    }
    state.failure?.let { item(key = "failure") { Failure(it, state.canBuy, onAction) } }
}

@Composable
private fun Failure(failure: PurchaseFailure, canBuy: Boolean, onAction: (PaymentUiAction) -> Unit) {
    PaymentCard(stringResource(R.string.shop_purchase_failed)) {
        Text(failure.error.messageText().asString())
        if (failure.canRetry) {
            PokeSecondaryButton(
                text = stringResource(R.string.ui_retry),
                onClick = { onAction(PaymentUiAction.RetryPurchase) },
                enabled = canBuy,
            )
            PokeSecondaryButton(
                text = stringResource(R.string.designsystem_cancel),
                onClick = { onAction(PaymentUiAction.DismissFailure) },
            )
        } else {
            PokeSecondaryButton(
                text = stringResource(R.string.shop_done),
                onClick = { onAction(PaymentUiAction.DismissFailure) },
            )
        }
    }
}
