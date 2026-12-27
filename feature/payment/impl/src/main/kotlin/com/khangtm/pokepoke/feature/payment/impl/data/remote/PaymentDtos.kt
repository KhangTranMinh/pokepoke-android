package com.khangtm.pokepoke.feature.payment.impl.data.remote

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
internal data class PaymentCatalogDto(
    val creditPacks: List<CreditPackDto>,
    val plans: List<PlanDto> = emptyList(),
    val benefits: List<BenefitDto> = emptyList(),
)

/** A plan or a benefit of a later version may have another shape: it is dropped, not the whole answer. */
@Serializable
internal data class PlanDto(val id: String? = null, val priceVnd: JsonElement? = null)

@Serializable
internal data class BenefitDto(val key: String? = null, val platforms: JsonElement? = null, val values: JsonElement? = null)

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
