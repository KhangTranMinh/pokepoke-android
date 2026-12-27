package com.khangtm.pokepoke.feature.payment.impl.data.local

import kotlinx.serialization.Serializable

/** The pending payment as it is written on the device. */
@Serializable
internal data class SavedPayment(
    val userId: String,
    val paymentId: String,
    val productId: String,
    val checkoutUrl: String,
)
