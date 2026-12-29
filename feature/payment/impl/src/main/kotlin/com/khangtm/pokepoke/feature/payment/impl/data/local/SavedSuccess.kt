package com.khangtm.pokepoke.feature.payment.impl.data.local

import kotlinx.serialization.Serializable

/** A success not told yet, as it is written on the device. */
@Serializable
internal data class SavedSuccess(
    val userId: String,
    val paymentId: String,
    val productId: String,
    val credits: Int? = null,
    val creditBalance: Int? = null,
)
