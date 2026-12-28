package com.khangtm.pokepoke.feature.inappmessage.impl.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT

internal interface MessagePreferencesApi {

    @GET("v1/me/message-preferences")
    suspend fun get(): MessagePreferencesDto

    @PUT("v1/me/message-preferences")
    suspend fun put(@Body body: MessagePreferencesDto): MessagePreferencesDto
}
