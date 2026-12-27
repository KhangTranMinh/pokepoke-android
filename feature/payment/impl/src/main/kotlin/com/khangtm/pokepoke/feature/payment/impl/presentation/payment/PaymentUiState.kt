package com.khangtm.pokepoke.feature.payment.impl.presentation.payment

import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentProgress
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentStatus

/** The one payment flow of the app, as both places that sell something draw it. */
internal data class PaymentUiState(
    val progress: PaymentProgress = PaymentProgress(),
    /** The product whose payment is being created. */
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

/** There is news about a payment to show. */
internal val PaymentUiState.hasSections: Boolean
    get() = progress.result != null || progress.pending != null || failure != null
