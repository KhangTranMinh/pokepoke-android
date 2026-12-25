package com.khangtm.pokepoke.feature.analytics.impl.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction

@Dao
internal interface QueuedEventDao {
    @Insert
    suspend fun insert(event: QueuedEventEntity)

    @Query("DELETE FROM queued_event WHERE rowid NOT IN (SELECT rowid FROM queued_event ORDER BY rowid DESC LIMIT :capacity)")
    suspend fun trim(capacity: Int)

    @Query("SELECT COUNT(*) FROM queued_event")
    suspend fun count(): Int

    @Transaction
    suspend fun add(event: QueuedEventEntity, capacity: Int): Int {
        insert(event)
        trim(capacity)
        return count()
    }

    @Query("SELECT * FROM queued_event ORDER BY rowid")
    suspend fun all(): List<QueuedEventEntity>

    @Query("DELETE FROM queued_event WHERE id IN (:ids)")
    suspend fun delete(ids: List<String>)

    @Query("DELETE FROM queued_event")
    suspend fun clear()
}
