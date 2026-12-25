package com.khangtm.pokepoke.feature.analytics.impl.data.remote

import com.khangtm.pokepoke.feature.auth.api.SKIP_AUTH_HEADER
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

/** Backend `docs/api.md` §15.1. The body of the `200` (accepted / duplicates / rejected) is not needed. */
internal interface EventApi {
    /** [skipAuth] non-null: no Bearer, and a `401` leaves the session alone. Null: the header is left out. */
    @POST("v1/events")
    suspend fun send(@Body body: EventBatchDto, @Header(SKIP_AUTH_HEADER) skipAuth: String?)
}
