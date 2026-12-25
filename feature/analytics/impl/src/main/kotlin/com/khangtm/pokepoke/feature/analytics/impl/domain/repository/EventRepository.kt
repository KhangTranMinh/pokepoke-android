package com.khangtm.pokepoke.feature.analytics.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.analytics.impl.domain.model.QueuedEvent

/** The queue of events on the device and `POST v1/events`. */
internal interface EventRepository {
    /** Stores [event], drops the oldest ones above [capacity] and returns how many are queued. */
    suspend fun add(event: QueuedEvent, capacity: Int): DataResult<Int>

    /** Oldest first. */
    suspend fun pending(): DataResult<List<QueuedEvent>>

    suspend fun delete(ids: List<String>): DataResult<Unit>

    suspend fun clear(): DataResult<Unit>

    /** The first events of [events] that fit in one request (count and body size). */
    suspend fun firstBatch(events: List<QueuedEvent>): DataResult<List<QueuedEvent>>

    /** [authorized] false: no Bearer, whoever is signed in. */
    suspend fun send(events: List<QueuedEvent>, authorized: Boolean): DataResult<Unit>
}
