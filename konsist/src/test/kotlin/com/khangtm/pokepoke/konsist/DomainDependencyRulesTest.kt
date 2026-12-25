package com.khangtm.pokepoke.konsist

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Automated rule 13 of docs/design/layers.md §5: `domain` never imports from a `data` package of the project. */
class DomainDependencyRulesTest {

    /** Production files of the features and of `:business:domain` whose package has a `domain` segment. */
    private val domainFiles: List<KoFileDeclaration> by lazy {
        Konsist.scopeFromProduction().files
            .filter { "/src/main/" in it.path }
            .filter { it.projectPath.startsWith(FEATURE_DIR) || it.projectPath.startsWith(BUSINESS_DOMAIN_DIR) }
            .filter { file -> file.packagee?.name.orEmpty().split(".").contains("domain") }
    }

    @Test
    fun `scope finds the domain files of the repo`() {
        // Guards against a rule that passes only because Konsist read nothing.
        assertTrue("Konsist found no domain file under feature/", domainFiles.any { it.projectPath.startsWith(FEATURE_DIR) })
        assertTrue(
            "Konsist found no domain file under business/domain/",
            domainFiles.any { it.projectPath.startsWith(BUSINESS_DOMAIN_DIR) },
        )
        assertTrue("Konsist read no import of the domain files", domainFiles.any { it.imports.isNotEmpty() })
    }

    @Test
    fun `rule 13 - domain does not import from a data package`() {
        val violations = domainFiles.flatMap { file ->
            file.imports.filter { isDataImport(it.name) }.map { "${file.projectPath}: imports ${it.name}" }
        }
        if (violations.isNotEmpty()) {
            fail("layers.md §5 rule 13: domain must not depend on data\n" + violations.joinToString("\n") { "  - $it" })
        }
    }

    @Test
    fun `rule 13 matches only the data packages of the project`() {
        assertEquals(true, isDataImport("com.khangtm.pokepoke.feature.auth.impl.data.remote.AuthApi"))
        assertEquals(true, isDataImport("com.khangtm.pokepoke.business.data.pokemon.remote.PokemonApi"))
        assertEquals(true, isDataImport("com.khangtm.pokepoke.business.data.*"))
        assertEquals(false, isDataImport("com.khangtm.pokepoke.feature.auth.impl.domain.repository.AuthRepository"))
        assertEquals(false, isDataImport("com.khangtm.pokepoke.business.domain.pokemon.repository.PokemonRepository"))
        assertEquals(false, isDataImport("com.example.impl.data.Thing"))
    }

    private fun isDataImport(name: String): Boolean = DATA_IMPORT.matches(name)

    private companion object {
        const val FEATURE_DIR = "/feature/"
        const val BUSINESS_DOMAIN_DIR = "/business/domain/"
        val DATA_IMPORT = Regex("""com\.khangtm\.pokepoke\.(.+\.impl|business)\.data\..+""")
    }
}
