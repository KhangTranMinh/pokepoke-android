package com.khangtm.pokepoke.feature.inappmessage.impl.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

internal interface InAppMessageApi {

    @GET("v1/me/inapp-messages")
    suspend fun messages(): InAppMessageListDto

    @POST("v1/me/inapp-messages/{id}/actions")
    suspend fun send(@Path("id") messageId: String, @Body body: InAppMessageActionDto)
}
