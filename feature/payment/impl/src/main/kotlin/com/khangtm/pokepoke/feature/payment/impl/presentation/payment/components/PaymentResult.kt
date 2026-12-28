package com.khangtm.pokepoke.feature.payment.impl.presentation.payment.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.payment.impl.domain.model.Payment
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.countText
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.ui.designsystem.component.PokeSecondaryButton
import com.khangtm.pokepoke.ui.translation.R

/** A payment that succeeded. */
@Composable
internal fun PaymentResult(payment: Payment, onAction: (PaymentUiAction) -> Unit) {
    PaymentCard(stringResource(R.string.payment_succeeded)) {
        payment.creditBalance?.let { Text(stringResource(R.string.payment_new_balance, countText(it))) }
        PokeSecondaryButton(
            text = stringResource(R.string.payment_done),
            onClick = { onAction(PaymentUiAction.DismissResult) },
        )
    }
}
