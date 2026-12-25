package com.khangtm.pokepoke.feature.heartbeat.impl.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

/** Backend `docs/api.md` §11.1. `204` with an empty body; the backend never answers `401` here. */
internal interface HeartbeatApi {
    @POST("v1/heartbeat")
    suspend fun send(@Body body: HeartbeatRequestDto)
}
