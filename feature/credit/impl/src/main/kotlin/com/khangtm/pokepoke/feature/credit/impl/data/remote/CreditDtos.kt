package com.khangtm.pokepoke.feature.credit.impl.data.remote

import kotlinx.serialization.Serializable

@Serializable
internal data class CreditDto(val balance: Int)

@Serializable
internal data class CreditEntriesDto(val items: List<CreditEntryDto>, val nextCursor: String? = null)

@Serializable
internal data class CreditEntryDto(
    val id: Long,
    val amount: Int,
    val balanceAfter: Int,
    val reason: String,
    val createdAt: String,
)
