package com.khangtm.pokepoke.feature.payment.impl.data.remote

import kotlinx.serialization.Serializable

@Serializable
internal data class TransactionPageDto(val items: List<TransactionDto>, val nextCursor: String? = null)

@Serializable
internal data class TransactionDto(
    val id: String,
    val kind: String,
    val productId: String,
    val amountVnd: Long,
    val status: String,
    val failureCode: String? = null,
    val cardLast4: String? = null,
    val credits: Int? = null,
    val periodStart: String? = null,
    val periodEnd: String? = null,
    val createdAt: String,
)
