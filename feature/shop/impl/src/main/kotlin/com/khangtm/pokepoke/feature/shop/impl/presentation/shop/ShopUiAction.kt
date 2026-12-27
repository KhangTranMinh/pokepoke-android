package com.khangtm.pokepoke.feature.shop.impl.presentation.shop

import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.PaymentUiAction

internal sealed interface ShopUiAction {
    data object OpenTransactions : ShopUiAction
    data object Back : ShopUiAction
    data object Reload : ShopUiAction

    /** The screen came to the front, also back from the payment page. */
    data object Resumed : ShopUiAction
    data object OpenSubscription : ShopUiAction
    data class Payment(val action: PaymentUiAction) : ShopUiAction
}
