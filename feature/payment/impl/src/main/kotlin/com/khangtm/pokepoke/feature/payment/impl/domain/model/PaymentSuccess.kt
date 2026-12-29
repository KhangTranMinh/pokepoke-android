package com.khangtm.pokepoke.feature.payment.impl.domain.model

/**
 * A payment that succeeded and the user has not been told about. [credits] is what the pack had when "buy" was pressed
 * on this device; null = not known, like a [creditBalance] the server did not send.
 */
internal data class PaymentSuccess(
    val paymentId: String,
    val productId: String,
    val credits: Int?,
    val creditBalance: Int?,
)
