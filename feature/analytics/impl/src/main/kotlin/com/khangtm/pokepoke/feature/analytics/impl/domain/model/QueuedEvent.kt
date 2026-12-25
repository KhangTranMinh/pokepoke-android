package com.khangtm.pokepoke.feature.analytics.impl.domain.model

import com.khangtm.pokepoke.feature.analytics.impl.domain.userId

/** [userId]: who was signed in when it happened; never sent, it only decides whether the request carries the Bearer. */
internal data class QueuedEvent(
    val id: String,
    val name: String,
    val sessionId: String,
    val seq: Int,
    val occurredAtMillis: Long,
    val properties: Map<String, String>,
    val userId: String?,
)
