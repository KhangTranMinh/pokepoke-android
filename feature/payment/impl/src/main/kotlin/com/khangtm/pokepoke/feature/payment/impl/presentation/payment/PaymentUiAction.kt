package com.khangtm.pokepoke.feature.payment.impl.presentation.payment

internal sealed interface PaymentUiAction {
    data class Buy(val productId: String) : PaymentUiAction
    data object RetryPurchase : PaymentUiAction
    data object DismissFailure : PaymentUiAction

    /** [isOpen] false: no browser took the page. */
    data class CheckoutOpened(val isOpen: Boolean) : PaymentUiAction
    data object ContinuePayment : PaymentUiAction
    data object CheckAgain : PaymentUiAction
    data object DismissResult : PaymentUiAction
}
