package com.khangtm.pokepoke.feature.credit.impl.data

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

/** Backend `docs/api.md` §14. */
internal interface CreditApi {
    @GET("v1/me/credit")
    suspend fun balance(): CreditDto

    @GET("v1/me/credit/entries")
    suspend fun entries(@Query("cursor") cursor: String?, @Query("limit") limit: Int): CreditEntriesDto
}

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
