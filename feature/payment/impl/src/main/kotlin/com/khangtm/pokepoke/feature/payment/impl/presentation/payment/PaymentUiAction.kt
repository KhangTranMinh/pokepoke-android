package com.khangtm.pokepoke.feature.payment.impl.presentation.payment

internal sealed interface PaymentUiAction {
    /** [credits] of a credit pack, to tell how many were added. */
    data class Buy(val productId: String, val credits: Int? = null) : PaymentUiAction
    data object RetryPurchase : PaymentUiAction
    data object DismissFailure : PaymentUiAction

    /** [isOpen] false: no browser took the page. */
    data class CheckoutOpened(val isOpen: Boolean) : PaymentUiAction
}
