package com.khangtm.pokepoke.feature.payment.impl.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/** Backend `docs/api.md` §19.1, §19.2. */
internal interface PaymentApi {
    @GET("v1/payments/products")
    suspend fun catalog(): PaymentCatalogDto

    @POST("v1/payments/orders")
    suspend fun createPayment(@Body body: PaymentBody): PaymentCheckoutDto

    @GET("v1/payments/orders/{id}")
    suspend fun payment(@Path("id") id: String): PaymentResponseDto
}
