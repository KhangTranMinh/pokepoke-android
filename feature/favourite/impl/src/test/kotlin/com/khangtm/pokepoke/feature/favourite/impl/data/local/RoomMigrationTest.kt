package com.khangtm.pokepoke.feature.favourite.impl.data.local

import android.content.Context
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Room migration tests (contracts.md 8b.2). Schemas come from `feature/favourite/impl/schemas`, which the `pokepoke.room`
 * convention plugin adds to the test assets.
 */
@RunWith(RobolectricTestRunner::class)
class RoomMigrationTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), FavouriteDatabase::class.java)

    private fun schemaExists(databaseClass: Class<*>, version: Int): Boolean =
        runCatching { context.assets.open("${databaseClass.canonicalName}/$version.json").close() }.isSuccess

    @Test
    fun `an exported schema file exists for the current version of the favourite database`() {
        assertTrue("FavouriteDatabase ${FavouriteDatabase.VERSION}.json is missing", schemaExists(FavouriteDatabase::class.java, FavouriteDatabase.VERSION))
    }

    @Test
    fun `favourite rows survive a migration from every version to the current one`() = runTest {
        for (from in 1..FavouriteDatabase.VERSION) {
            val name = "favourite-migration-from-$from"
            helper.createDatabase(name, from).use { seedFavourite(it, from) }
            helper.runMigrationsAndValidate(name, FavouriteDatabase.VERSION, true, *FAVOURITE_MIGRATIONS).close()

            val database = buildFavouriteDatabase(context, name)
            try {
                val dao = database.favouriteDao()
                assertEquals("from version $from", FavouriteEntity(25, 1000), dao.find(25))
                assertEquals("from version $from", FavouriteEntity(133, 2000), dao.find(133))
            } finally {
                database.close()
            }
        }
    }

    @Test
    fun `favourite database is never destructive, even when the file is newer than the app`() {
        val name = "favourite-not-destructive"
        helper.createDatabase(name, FavouriteDatabase.VERSION).use {
            seedFavourite(it, FavouriteDatabase.VERSION)
            it.version = FavouriteDatabase.VERSION + 1
        }

        // With fallbackToDestructiveMigration the rows would be wiped silently; without it Room refuses to open.
        val database = buildFavouriteDatabase(context, name)
        try {
            assertThrows(IllegalStateException::class.java) { database.openHelper.writableDatabase }
        } finally {
            database.close()
        }
        val raw = context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null)
        raw.use {
            it.rawQuery("SELECT COUNT(*) FROM favourite", null).use { c ->
                c.moveToFirst()
                assertEquals(2, c.getInt(0))
            }
        }
    }

    /** Seeds the old [version]; a new version needs its own branch here because the SQL changes with the schema. */
    private fun seedFavourite(db: SupportSQLiteDatabase, version: Int) {
        when (version) {
            1 -> {
                db.execSQL("INSERT INTO favourite (pokemon_id, added_at) VALUES (25, 1000)")
                db.execSQL("INSERT INTO favourite (pokemon_id, added_at) VALUES (133, 2000)")
            }
            else -> error("Add a seed for FavouriteDatabase version $version")
        }
    }
}
