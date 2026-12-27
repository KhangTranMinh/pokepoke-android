package com.khangtm.pokepoke.feature.payment.impl.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentFailure
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun failureText(failure: PaymentFailure): String = stringResource(
    when (failure) {
        PaymentFailure.CARD_DECLINED -> R.string.payment_failure_card_declined
        PaymentFailure.INSUFFICIENT_FUNDS -> R.string.payment_failure_insufficient_funds
        PaymentFailure.CARD_EXPIRED -> R.string.payment_failure_card_expired
        PaymentFailure.OTP_FAILED -> R.string.payment_failure_otp_failed
        PaymentFailure.OTHER -> R.string.payment_failure_other
    },
)
