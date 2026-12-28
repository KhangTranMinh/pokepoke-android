package com.khangtm.pokepoke.feature.payment.impl.presentation.topup

import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction

internal sealed interface TopUpUiAction {
    data object Reload : TopUpUiAction

    /** The page came to the front, also back from the payment page. */
    data object Resumed : TopUpUiAction
    data object Paused : TopUpUiAction
    data class Payment(val action: PaymentUiAction) : TopUpUiAction
}
