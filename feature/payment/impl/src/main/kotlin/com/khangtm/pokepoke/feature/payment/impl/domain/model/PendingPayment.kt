package com.khangtm.pokepoke.feature.payment.impl.domain.model

/** A payment without a result, kept on the device so it is asked for again after the app was closed. */
internal data class PendingPayment(
    val userId: String,
    val paymentId: String,
    val productId: String,
    val checkoutUrl: String,
)
