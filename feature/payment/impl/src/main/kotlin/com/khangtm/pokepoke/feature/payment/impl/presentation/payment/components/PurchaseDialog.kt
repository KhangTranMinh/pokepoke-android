package com.khangtm.pokepoke.feature.payment.impl.presentation.payment.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiState
import com.khangtm.pokepoke.ui.designsystem.component.PokeDialog
import com.khangtm.pokepoke.ui.state.asString
import com.khangtm.pokepoke.ui.state.messageText
import com.khangtm.pokepoke.ui.translation.R

/**
 * The press on "buy" that got no payment or no page, on the screen it was made on. A success not told yet comes first:
 * this waits for it to be closed.
 */
@Composable
internal fun PurchaseDialog(state: PaymentUiState, onAction: (PaymentUiAction) -> Unit) {
    if (state.progress.success != null) return
    val failure = state.failure
    if (failure == null && !state.noBrowser) return
    val canRetry = failure != null && failure.canRetry && state.canBuy
    PokeDialog(
        title = stringResource(R.string.payment_purchase_failed),
        text = failure?.error?.messageText()?.asString() ?: stringResource(R.string.payment_no_browser),
        confirmText = stringResource(if (canRetry) R.string.ui_retry else R.string.payment_done),
        onConfirm = { onAction(if (canRetry) PaymentUiAction.RetryPurchase else PaymentUiAction.DismissFailure) },
        dismissText = if (canRetry) stringResource(R.string.designsystem_cancel) else null,
        onDismiss = { onAction(PaymentUiAction.DismissFailure) },
        dismissOnClickOutside = false,
    )
}
