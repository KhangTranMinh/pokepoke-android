package com.khangtm.pokepoke.feature.payment.impl.presentation.payment.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentStatus
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.failureText
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiState
import com.khangtm.pokepoke.ui.designsystem.component.PokePrimaryButton
import com.khangtm.pokepoke.ui.designsystem.component.PokeSecondaryButton
import com.khangtm.pokepoke.ui.translation.R

/** The payment without a result: what is known, and the ways on. */
@Composable
internal fun PendingPaymentStatus(state: PaymentUiState, onAction: (PaymentUiAction) -> Unit) {
    val latest = state.progress.latest
    val isProcessing = latest?.status == PaymentStatus.PROCESSING
    val title = when {
        isProcessing -> R.string.payment_processing
        latest == null && !state.checkFailed -> R.string.payment_checking
        else -> R.string.payment_unfinished
    }
    PaymentCard(stringResource(title)) {
        if (isProcessing) Text(stringResource(R.string.payment_processing_message))
        latest?.failure?.takeIf { !isProcessing }?.let { Text(failureText(it)) }
        if (state.checkFailed) Text(stringResource(R.string.payment_check_failed))
        if (state.noBrowser) {
            Text(stringResource(R.string.payment_no_browser), color = MaterialTheme.colorScheme.error)
        }
        if (!isProcessing) {
            PokePrimaryButton(
                text = stringResource(R.string.payment_continue),
                onClick = { onAction(PaymentUiAction.ContinuePayment) },
                enabled = !state.isPageOpen,
            )
        }
        PokeSecondaryButton(
            text = stringResource(R.string.payment_check_again),
            onClick = { onAction(PaymentUiAction.CheckAgain) },
            loading = state.isChecking,
        )
    }
}
