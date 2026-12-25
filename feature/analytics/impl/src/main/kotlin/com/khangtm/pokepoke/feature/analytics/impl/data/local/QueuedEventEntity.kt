package com.khangtm.pokepoke.feature.analytics.impl.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** [properties] is a JSON object of strings. The insertion order is the `rowid`. */
@Entity(tableName = "queued_event")
internal data class QueuedEventEntity(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(name = "session_id") val sessionId: String,
    val seq: Int,
    @ColumnInfo(name = "occurred_at") val occurredAt: Long,
    val properties: String,
    @ColumnInfo(name = "user_id") val userId: String?,
)
