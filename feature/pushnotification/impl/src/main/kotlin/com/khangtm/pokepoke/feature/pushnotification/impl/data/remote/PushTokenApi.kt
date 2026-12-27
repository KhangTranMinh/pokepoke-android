package com.khangtm.pokepoke.feature.pushnotification.impl.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.PUT
import retrofit2.http.Path

internal interface PushTokenApi {

    /** [installationId] is the one of `X-Installation-Id`. */
    @PUT("v1/me/devices/{installationId}/push-token")
    suspend fun register(@Path("installationId") installationId: String, @Body body: PushTokenDto)

    @DELETE("v1/me/devices/{installationId}/push-token")
    suspend fun unregister(@Path("installationId") installationId: String)
}
