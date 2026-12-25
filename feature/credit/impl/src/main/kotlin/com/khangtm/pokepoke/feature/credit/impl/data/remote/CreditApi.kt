package com.khangtm.pokepoke.feature.credit.impl.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/** Backend `docs/api.md` §14. */
internal interface CreditApi {
    @GET("v1/me/credit")
    suspend fun balance(): CreditDto

    @GET("v1/me/credit/entries")
    suspend fun entries(@Query("cursor") cursor: String?, @Query("limit") limit: Int): CreditEntriesDto
}
