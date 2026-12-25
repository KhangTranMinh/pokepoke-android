package com.khangtm.pokepoke.feature.analytics.impl.data.local

import android.content.Context
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * `analytics.db` against its exported schemas (`feature/analytics/impl/schemas`). Version 1 has no migration yet; a
 * version 2 without one, or without an exported schema, fails here.
 */
@RunWith(RobolectricTestRunner::class)
class AnalyticsDatabaseMigrationTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AnalyticsDatabase::class.java)

    @Test
    fun `queued events of every exported version are still there in the current one`() = runTest {
        for (from in 1..AnalyticsDatabase.VERSION) {
            val name = "analytics-from-$from"
            helper.createDatabase(name, from).use {
                it.execSQL(
                    "INSERT INTO queued_event (id, name, session_id, seq, occurred_at, properties, user_id) " +
                        "VALUES ('e1', 'app_opened', 's1', 1, 1000, '{}', NULL)",
                )
            }
            helper.runMigrationsAndValidate(name, AnalyticsDatabase.VERSION, true).close()

            val database = buildAnalyticsDatabase(context, name)
            try {
                assertEquals(
                    "from version $from",
                    listOf(QueuedEventEntity("e1", "app_opened", "s1", 1, 1000, "{}", null)),
                    database.queuedEventDao().all(),
                )
            } finally {
                database.close()
            }
        }
    }
}
