package com.khangtm.pokepoke.feature.shop.impl.presentation

internal sealed interface ShopUiAction {
    data object Back : ShopUiAction
    data object Reload : ShopUiAction

    /** The screen came to the front, also back from the payment page. */
    data object Resumed : ShopUiAction
    data class Buy(val productId: String) : ShopUiAction
    data object RetryPurchase : ShopUiAction
    data object DismissFailure : ShopUiAction

    /** [isOpen] false: no browser took the page. */
    data class CheckoutOpened(val isOpen: Boolean) : ShopUiAction
    data object ContinuePayment : ShopUiAction
    data object CheckAgain : ShopUiAction
    data object DismissResult : ShopUiAction
}
