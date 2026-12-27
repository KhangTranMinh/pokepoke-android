package com.khangtm.pokepoke.feature.payment.impl.domain.model

/** A payment as the server last told it. [creditBalance] comes only with a succeeded credit pack. */
internal data class Payment(
    val id: String,
    val productId: String,
    val status: PaymentStatus,
    val failure: PaymentFailure?,
    val creditBalance: Int?,
)
