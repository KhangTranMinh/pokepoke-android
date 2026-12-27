package com.khangtm.pokepoke.feature.payment.impl.presentation.payment.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.ui.designsystem.component.PokeSecondaryButton
import com.khangtm.pokepoke.ui.translation.R
import com.khangtm.pokepoke.feature.payment.impl.domain.model.Payment
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentFailure
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentStatus
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.countText
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.failureText
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction

/** How the payment ended. */
@Composable
internal fun PaymentResult(payment: Payment, onAction: (PaymentUiAction) -> Unit) {
    val title = when (payment.status) {
        PaymentStatus.SUCCEEDED -> R.string.payment_succeeded
        PaymentStatus.CANCELED -> R.string.payment_canceled
        else -> R.string.payment_expired
    }
    PaymentCard(stringResource(title)) {
        if (payment.status == PaymentStatus.SUCCEEDED) {
            payment.creditBalance?.let { Text(stringResource(R.string.payment_new_balance, countText(it))) }
        } else {
            payment.failure?.let { Text(failureText(it)) }
            // A plan payment canceled with no refused card: the server had that plan already, or the user gave up.
            val isPlanCanceled = payment.status == PaymentStatus.CANCELED && PlanId.of(payment.productId) != null
            if (isPlanCanceled && payment.failure == null) Text(stringResource(R.string.payment_plan_not_charged))
        }
        PokeSecondaryButton(
            text = stringResource(R.string.payment_done),
            onClick = { onAction(PaymentUiAction.DismissResult) },
        )
    }
}
