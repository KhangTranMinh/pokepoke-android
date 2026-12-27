package com.khangtm.pokepoke.feature.shop.impl.presentation.payment.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.shop.impl.domain.model.PaymentStatus
import com.khangtm.pokepoke.feature.shop.impl.presentation.components.failureText
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.PaymentUiState
import com.khangtm.pokepoke.ui.designsystem.PokePrimaryButton
import com.khangtm.pokepoke.ui.designsystem.PokeSecondaryButton
import com.khangtm.pokepoke.ui.translation.R

/** The payment without a result: what is known, and the ways on. */
@Composable
internal fun PendingPaymentStatus(state: PaymentUiState, onAction: (PaymentUiAction) -> Unit) {
    val latest = state.progress.latest
    val isProcessing = latest?.status == PaymentStatus.PROCESSING
    val title = when {
        isProcessing -> R.string.shop_processing
        latest == null && !state.checkFailed -> R.string.shop_checking
        else -> R.string.shop_unfinished
    }
    PaymentCard(stringResource(title)) {
        if (isProcessing) Text(stringResource(R.string.shop_processing_message))
        latest?.failure?.takeIf { !isProcessing }?.let { Text(failureText(it)) }
        if (state.checkFailed) Text(stringResource(R.string.shop_check_failed))
        if (state.noBrowser) {
            Text(stringResource(R.string.shop_no_browser), color = MaterialTheme.colorScheme.error)
        }
        if (!isProcessing) {
            PokePrimaryButton(
                text = stringResource(R.string.shop_continue),
                onClick = { onAction(PaymentUiAction.ContinuePayment) },
                enabled = !state.isPageOpen,
            )
        }
        PokeSecondaryButton(
            text = stringResource(R.string.shop_check_again),
            onClick = { onAction(PaymentUiAction.CheckAgain) },
            loading = state.isChecking,
        )
    }
}
