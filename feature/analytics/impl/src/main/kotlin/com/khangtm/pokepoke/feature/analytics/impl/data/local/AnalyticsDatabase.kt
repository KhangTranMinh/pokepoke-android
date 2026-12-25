package com.khangtm.pokepoke.feature.analytics.impl.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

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
