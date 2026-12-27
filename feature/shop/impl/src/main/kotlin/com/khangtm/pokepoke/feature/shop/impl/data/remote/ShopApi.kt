package com.khangtm.pokepoke.feature.shop.impl.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/** Backend `docs/api.md` §19.1, §19.2. */
internal interface ShopApi {
    @GET("v1/store")
    suspend fun catalog(): ShopCatalogDto

    @POST("v1/payments")
    suspend fun createPayment(@Body body: PaymentBody): PaymentCheckoutDto

    @GET("v1/payments/{id}")
    suspend fun payment(@Path("id") id: String): PaymentResponseDto
}
