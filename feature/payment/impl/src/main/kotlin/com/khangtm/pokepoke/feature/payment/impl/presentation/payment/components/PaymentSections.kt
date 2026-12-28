package com.khangtm.pokepoke.feature.payment.impl.presentation.payment.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiState
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.isProcessingOn
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PurchaseFailure
import com.khangtm.pokepoke.ui.designsystem.component.PokeSecondaryButton
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.state.asString
import com.khangtm.pokepoke.ui.state.messageText
import com.khangtm.pokepoke.ui.translation.R

/**
 * The payment that succeeded, the one being processed (on its own screen, [plans] = Subscription), and the press that
 * got no page; only with [hasSections].
 */
@Composable
internal fun PaymentSections(state: PaymentUiState, plans: Boolean, onAction: (PaymentUiAction) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(PokeSpacing.md)) {
        state.progress.result?.let { PaymentResult(it, onAction) }
        if (state.isProcessingOn(plans)) ProcessingLine()
        state.failure?.let { Failure(it, state.canBuy, onAction) }
        if (state.noBrowser) NoBrowser(onAction)
    }
}

@Composable
private fun Failure(failure: PurchaseFailure, canBuy: Boolean, onAction: (PaymentUiAction) -> Unit) {
    PaymentCard(stringResource(R.string.payment_purchase_failed)) {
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
                text = stringResource(R.string.payment_done),
                onClick = { onAction(PaymentUiAction.DismissFailure) },
            )
        }
    }
}

@Composable
private fun NoBrowser(onAction: (PaymentUiAction) -> Unit) {
    PaymentCard(stringResource(R.string.payment_purchase_failed)) {
        Text(stringResource(R.string.payment_no_browser))
        PokeSecondaryButton(
            text = stringResource(R.string.payment_done),
            onClick = { onAction(PaymentUiAction.DismissFailure) },
        )
    }
}
