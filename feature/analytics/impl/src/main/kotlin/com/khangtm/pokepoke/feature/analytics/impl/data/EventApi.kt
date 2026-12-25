package com.khangtm.pokepoke.feature.analytics.impl.data

import com.khangtm.pokepoke.feature.auth.api.SKIP_AUTH_HEADER
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

/** Backend `docs/api.md` §15.1. The body of the `200` (accepted / duplicates / rejected) is not needed. */
internal interface EventApi {
    /** [skipAuth] non-null: no Bearer, and a `401` leaves the session alone. Null: the header is left out. */
    @POST("v1/events")
    suspend fun send(@Body body: EventBatchDto, @Header(SKIP_AUTH_HEADER) skipAuth: String?)
}

@Serializable
internal data class EventBatchDto(val events: List<EventDto>)

@Serializable
internal data class EventDto(
    val id: String,
    val name: String,
    val sessionId: String,
    val seq: Int,
    val occurredAt: String,
    val properties: Map<String, JsonPrimitive>,
)
