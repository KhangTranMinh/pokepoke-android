package com.khangtm.pokepoke.feature.payment.impl.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/** Backend `docs/api.md` §19.4. */
internal interface TransactionApi {
    @GET("v1/payments/transactions")
    suspend fun transactions(
        @Query("type") type: String,
        @Query("cursor") cursor: String?,
        @Query("limit") limit: Int,
    ): TransactionPageDto
}
