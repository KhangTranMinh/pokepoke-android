package com.khangtm.pokepoke.feature.shop.impl.data.remote

import kotlinx.serialization.Serializable

/** The plans and benefits of the same answer are not read yet (T50). */
@Serializable
internal data class ShopCatalogDto(val creditPacks: List<CreditPackDto>)

@Serializable
internal data class CreditPackDto(val id: String, val credits: Int, val priceVnd: Long)

@Serializable
internal data class PaymentBody(val requestId: String, val productId: String)

@Serializable
internal data class PaymentDto(
    val id: String,
    val productId: String,
    val status: String,
    val lastFailureCode: String? = null,
    val creditBalance: Int? = null,
)

@Serializable
internal data class PaymentResponseDto(val payment: PaymentDto)

@Serializable
internal data class PaymentCheckoutDto(val payment: PaymentDto, val checkoutUrl: String)
