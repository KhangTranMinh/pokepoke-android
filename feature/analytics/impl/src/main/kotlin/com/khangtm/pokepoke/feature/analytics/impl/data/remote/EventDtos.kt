package com.khangtm.pokepoke.feature.analytics.impl.data.remote

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive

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
