package com.khangtm.pokepoke.konsist

import com.lemonappdev.konsist.api.Konsist
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Every screen is in the usage events: a new `XxxNavKey` needs a branch in the `ScreenNameMapper` of its feature. */
class ScreenNameRulesTest {

    private val productionFiles by lazy { Konsist.scopeFromProduction().files.filter { "/src/main/" in it.path } }

    private val navKeys: List<String> by lazy {
        productionFiles.flatMap { file -> (file.classes().map { it.name } + file.objects().map { it.name }) }
            .filter { it.endsWith("NavKey") }
    }

    private val mapperSources: List<String> by lazy {
        productionFiles.filter { it.name.endsWith("ScreenNameMapper") }.map { it.text }
    }

    @Test
    fun `scope finds the keys and the mappers`() {
        assertTrue("Konsist found no *NavKey", navKeys.isNotEmpty())
        assertTrue("Konsist found no *ScreenNameMapper file", mapperSources.size > 1)
    }

    @Test
    fun `every NavKey has a screen name`() {
        val missing = navKeys.filter { key -> mapperSources.none { names(it, key) } }
        if (missing.isNotEmpty()) {
            fail("No ScreenNameMapper names these keys (backend api.md §15.3): ${missing.joinToString()}")
        }
    }

    @Test
    fun `a branch of a when names a key, a mention does not`() {
        assertEquals(true, names("""HomeNavKey -> ScreenView("home")""", "HomeNavKey"))
        assertEquals(true, names("""is LoginNavKey -> ScreenView("login")""", "LoginNavKey"))
        assertEquals(false, names("import x.HomeNavKey", "HomeNavKey"))
        assertEquals(false, names("""MyHomeNavKey -> x""", "HomeNavKey"))
    }

    private fun names(source: String, key: String): Boolean = Regex("""\b$key\s*->""").containsMatchIn(source)
}
