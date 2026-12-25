package com.khangtm.pokepoke.feature.analytics.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.feature.analytics.impl.data.local.QueuedEventDao
import com.khangtm.pokepoke.feature.analytics.impl.data.local.QueuedEventEntity
import com.khangtm.pokepoke.feature.analytics.impl.data.remote.EventApi
import com.khangtm.pokepoke.feature.analytics.impl.data.remote.EventBatchDto
import com.khangtm.pokepoke.feature.analytics.impl.data.remote.EventDto
import com.khangtm.pokepoke.feature.analytics.impl.domain.model.QueuedEvent
import com.khangtm.pokepoke.feature.analytics.impl.domain.repository.EventRepository
import java.time.Instant
import javax.inject.Inject
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive

/** Limits of one request (backend `docs/api.md` §15.1). */
internal const val MAX_BATCH_EVENTS = 30
internal const val MAX_BODY_BYTES = 16 * 1024

/** Never logs what an event holds. */
internal class EventRepositoryImpl @Inject constructor(
    private val dao: QueuedEventDao,
    private val api: EventApi,
    private val json: Json,
    private val errorCodeParser: HttpErrorCodeParser,
) : EventRepository {

    override suspend fun add(event: QueuedEvent, capacity: Int): DataResult<Int> =
        dataResultOf({ DataError.Local.Write(it) }) { dao.add(event.toEntity(), capacity) }

    override suspend fun pending(): DataResult<List<QueuedEvent>> =
        dataResultOf({ DataError.Local.Read(it) }) { dao.all().map { it.toModel() } }

    override suspend fun delete(ids: List<String>): DataResult<Unit> =
        dataResultOf({ DataError.Local.Write(it) }) { dao.delete(ids) }

    override suspend fun clear(): DataResult<Unit> = dataResultOf({ DataError.Local.Write(it) }) { dao.clear() }

    override suspend fun firstBatch(events: List<QueuedEvent>): DataResult<List<QueuedEvent>> =
        dataResultOf({ DataError.Unexpected(it) }) {
            var batch = events.take(MAX_BATCH_EVENTS)
            // The same Json as the one Retrofit writes the body with.
            while (batch.size > 1 && json.encodeToString(batch.toDto()).encodeToByteArray().size > MAX_BODY_BYTES) {
                batch = batch.dropLast(1)
            }
            batch
        }

    override suspend fun send(events: List<QueuedEvent>, authorized: Boolean): DataResult<Unit> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            api.send(events.toDto(), skipAuth = if (authorized) null else "true")
        }

    private fun QueuedEvent.toEntity() =
        QueuedEventEntity(id, name, sessionId, seq, occurredAtMillis, json.encodeToString(properties), userId)

    private fun QueuedEventEntity.toModel() =
        QueuedEvent(id, name, sessionId, seq, occurredAt, json.decodeFromString<Map<String, String>>(properties), userId)

    private fun List<QueuedEvent>.toDto() = EventBatchDto(
        map { event ->
            EventDto(
                id = event.id,
                name = event.name,
                sessionId = event.sessionId,
                seq = event.seq,
                occurredAt = Instant.ofEpochMilli(event.occurredAtMillis).toString(),
                properties = event.properties.mapValues { (key, value) -> property(key, value) },
            )
        },
    )

    /** `pokemonId` is a number on the wire. */
    private fun property(key: String, value: String): JsonPrimitive =
        value.toIntOrNull()?.takeIf { key == "pokemonId" }?.let { JsonPrimitive(it) } ?: JsonPrimitive(value)
}
