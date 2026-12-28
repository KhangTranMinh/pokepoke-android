package com.khangtm.pokepoke.business.pokemon.impl.data.local

import android.content.Context
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Room migration tests (contracts.md 8b.2). Schemas come from `business/pokemon/impl/schemas`, which the `pokepoke.room`
 * convention plugin adds to the test assets.
 */
@RunWith(RobolectricTestRunner::class)
class RoomMigrationTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), PokemonDatabase::class.java)

    private fun schemaExists(databaseClass: Class<*>, version: Int): Boolean =
        runCatching { context.assets.open("${databaseClass.canonicalName}/$version.json").close() }.isSuccess

    @Test
    fun `an exported schema file exists for the current version of the pokemon database`() {
        assertTrue("PokemonDatabase ${PokemonDatabase.VERSION}.json is missing", schemaExists(PokemonDatabase::class.java, PokemonDatabase.VERSION))
    }

    @Test
    fun `pokemon cache from an older version opens without a crash and is dropped`() {
        for (from in 1 until PokemonDatabase.VERSION) {
            val name = "pokemon-from-$from"
            helper.createDatabase(name, from).use {
                it.execSQL("INSERT INTO pokemon (id, name, image_url, list_position) VALUES (25, 'pikachu', 'img', 0)")
                it.execSQL("INSERT INTO list_meta (id, total_count) VALUES (0, 1)")
            }

            val database = buildPokemonDatabase(context, name)
            try {
                database.openHelper.writableDatabase.query("SELECT COUNT(*) FROM pokemon").use { c ->
                    c.moveToFirst()
                    assertEquals("from version $from", 0, c.getInt(0))
                }
                database.openHelper.writableDatabase.query("SELECT COUNT(*) FROM list_meta").use { c ->
                    c.moveToFirst()
                    assertEquals(0, c.getInt(0))
                }
            } finally {
                database.close()
            }
        }
    }
}
