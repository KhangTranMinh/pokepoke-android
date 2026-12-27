package com.khangtm.pokepoke.feature.shop.impl.presentation.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.ui.designsystem.PokeSecondaryButton
import com.khangtm.pokepoke.ui.translation.R
import com.khangtm.pokepoke.feature.shop.impl.domain.model.Payment
import com.khangtm.pokepoke.feature.shop.impl.domain.model.PaymentFailure
import com.khangtm.pokepoke.feature.shop.impl.domain.model.PaymentStatus
import com.khangtm.pokepoke.feature.shop.impl.presentation.ShopUiAction

/** How the payment ended. */
@Composable
internal fun PaymentResult(payment: Payment, onAction: (ShopUiAction) -> Unit) {
    val title = when (payment.status) {
        PaymentStatus.SUCCEEDED -> R.string.shop_succeeded
        PaymentStatus.CANCELED -> R.string.shop_canceled
        else -> R.string.shop_expired
    }
    PaymentCard(stringResource(title)) {
        if (payment.status == PaymentStatus.SUCCEEDED) {
            payment.creditBalance?.let { Text(stringResource(R.string.shop_new_balance, countText(it))) }
        } else {
            payment.failure?.let { Text(failureText(it)) }
        }
        PokeSecondaryButton(
            text = stringResource(R.string.shop_done),
            onClick = { onAction(ShopUiAction.DismissResult) },
        )
    }
}

@Composable
internal fun failureText(failure: PaymentFailure): String = stringResource(
    when (failure) {
        PaymentFailure.CARD_DECLINED -> R.string.shop_failure_card_declined
        PaymentFailure.INSUFFICIENT_FUNDS -> R.string.shop_failure_insufficient_funds
        PaymentFailure.CARD_EXPIRED -> R.string.shop_failure_card_expired
        PaymentFailure.OTP_FAILED -> R.string.shop_failure_otp_failed
        PaymentFailure.OTHER -> R.string.shop_failure_other
    },
)
