package com.khangtm.pokepoke.feature.analytics.impl.data

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction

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

/** A queue of events not sent yet. A schema change needs a migration: nothing is thrown away silently. */
@Database(entities = [QueuedEventEntity::class], version = AnalyticsDatabase.VERSION)
internal abstract class AnalyticsDatabase : RoomDatabase() {
    abstract fun queuedEventDao(): QueuedEventDao

    companion object {
        const val NAME = "analytics.db"
        const val VERSION = 1
    }
}

internal fun buildAnalyticsDatabase(context: Context, name: String = AnalyticsDatabase.NAME): AnalyticsDatabase =
    Room.databaseBuilder(context, AnalyticsDatabase::class.java, name).build()
