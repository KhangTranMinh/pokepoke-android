package com.khangtm.pokepoke.feature.payment.impl.presentation.payment

import com.khangtm.pokepoke.feature.payment.impl.domain.model.Payment
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentProgress
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentStatus
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId

/** The one payment flow of the app, as both places that sell something draw it. */
internal data class PaymentUiState(
    val progress: PaymentProgress = PaymentProgress(),
    /** The product whose payment is being created. */
    val buyingProductId: String? = null,
    val failure: PurchaseFailure? = null,
    /** A payment page the screen has to open now. */
    val checkoutUrl: String? = null,
    /** The payment page was opened and the user has not come back yet. */
    val isPageOpen: Boolean = false,
    /** Nothing on the phone can show the payment page. */
    val noBrowser: Boolean = false,
) {
    /** The payment the server is still working on. */
    val processing: Payment?
        get() = progress.latest?.takeIf { it.status == PaymentStatus.PROCESSING }

    /** Not while a payment is being created, its page is open, or one is being processed. */
    val canBuy: Boolean
        get() = buyingProductId == null && checkoutUrl == null && !isPageOpen && processing == null
}

/** The payment being processed, on the screen it belongs to: a plan's on Subscription, a credit pack's on Credit. */
internal fun PaymentUiState.isProcessingOn(plans: Boolean): Boolean =
    processing?.let { (PlanId.of(it.productId) != null) == plans } == true

/** There is something about a payment to show on the Subscription screen ([plans]) or the Credit page. */
internal fun PaymentUiState.hasSections(plans: Boolean): Boolean =
    progress.result != null || failure != null || noBrowser || isProcessingOn(plans)
