package com.khangtm.pokepoke.feature.shop.impl.presentation

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.feature.shop.impl.domain.model.CreditPack
import com.khangtm.pokepoke.feature.shop.impl.domain.model.PaymentProgress
import com.khangtm.pokepoke.feature.shop.impl.domain.model.PaymentStatus

internal sealed interface ShopPacks {
    data object Loading : ShopPacks
    data class Error(val error: AppError) : ShopPacks
    data class Loaded(val packs: List<CreditPack>) : ShopPacks
}

internal data class ShopUiState(
    val packs: ShopPacks = ShopPacks.Loading,
    /** Null while the `credit_balance` flag is off or nothing is saved. */
    val balance: CreditBalance? = null,
    val progress: PaymentProgress = PaymentProgress(),
    /** The pack whose payment is being created. */
    val buyingProductId: String? = null,
    val failure: PurchaseFailure? = null,
    val isChecking: Boolean = false,
    /** The last question about the pending payment got no answer. */
    val checkFailed: Boolean = false,
    /** A payment page the screen has to open now. */
    val checkoutUrl: String? = null,
    /** The payment page was opened and the user has not come back yet. */
    val isPageOpen: Boolean = false,
    /** Nothing on the phone can show the payment page. */
    val noBrowser: Boolean = false,
) {
    /** Not while a payment is being created, its page is open, or an earlier one is still being processed or first asked. */
    val canBuy: Boolean
        get() = buyingProductId == null && checkoutUrl == null && !isPageOpen &&
            progress.latest?.status != PaymentStatus.PROCESSING &&
            !(progress.pending != null && progress.latest == null && isChecking)
}
