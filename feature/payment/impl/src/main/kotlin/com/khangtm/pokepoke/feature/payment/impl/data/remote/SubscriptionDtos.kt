package com.khangtm.pokepoke.feature.payment.impl.data.remote

import kotlinx.serialization.Serializable

@Serializable
internal data class SubscriptionResponseDto(val subscription: SubscriptionDto? = null)

@Serializable
internal data class SubscriptionDto(
    val planId: String,
    val status: String,
    val currentPeriodStart: String,
    val currentPeriodEnd: String,
    val graceEndsAt: String? = null,
    val nextPlanId: String? = null,
    val cardLast4: String? = null,
    val testMode: Boolean = false,
)

@Serializable
internal data class PlanChangeBody(val planId: String)
