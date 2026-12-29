package com.khangtm.pokepoke.feature.payment.impl.presentation.result

internal sealed interface PaymentResultUiAction {
    data class WindowFocus(val isFocused: Boolean) : PaymentResultUiAction

    /** OK, or back. */
    data object Dismiss : PaymentResultUiAction
}
