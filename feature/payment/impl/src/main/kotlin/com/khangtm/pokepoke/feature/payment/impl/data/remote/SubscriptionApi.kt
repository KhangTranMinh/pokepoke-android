package com.khangtm.pokepoke.feature.payment.impl.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/** Backend `docs/api.md` §19.3. */
internal interface SubscriptionApi {
    @GET("v1/payments/subscription")
    suspend fun subscription(): SubscriptionResponseDto

    @POST("v1/payments/subscription/cancel")
    suspend fun cancel(): SubscriptionResponseDto

    @POST("v1/payments/subscription/resume")
    suspend fun resume(): SubscriptionResponseDto

    @POST("v1/payments/subscription/plan-change")
    suspend fun changePlan(@Body body: PlanChangeBody): SubscriptionResponseDto
}
