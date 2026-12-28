package com.khangtm.pokepoke.konsist

import com.lemonappdev.konsist.api.Konsist
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** docs/design/layers.md §5 rule 15: `:core:*` knows nothing about dependency injection; `:app` wires it. */
class CoreWithoutDiRulesTest {

    private val coreFiles by lazy {
        Konsist.scopeFromProject().files.filter { it.projectPath.startsWith("/core/") }
    }

    private val coreBuildFiles by lazy {
        File(Konsist.scopeFromProject().files.first { it.projectPath.startsWith("/core/") }.let { it.path.removeSuffix(it.projectPath) }, "core")
            .walkTopDown()
            .onEnter { it.name != "build" && it.name != "src" }
            .filter { it.name == "build.gradle.kts" }
            .toList()
    }

    @Test
    fun `scope finds the files of core`() {
        assertTrue("Konsist found no Kotlin file under core/", coreFiles.size > 20)
        assertTrue("No build file found under core/", coreBuildFiles.size > 5)
    }

    @Test
    fun `rule 15 - core does not import Dagger or Hilt`() {
        val violations = coreFiles.flatMap { file ->
            file.imports.filter { it.name.startsWith("dagger.") }.map { "${file.projectPath}: imports ${it.name}" }
        }
        assertEquals("layers.md §5 rule 15", emptyList<String>(), violations)
    }

    @Test
    fun `rule 15 - no core module applies Hilt`() {
        val violations = coreBuildFiles.filter { "hilt" in it.readText().lowercase() }.map { it.path }
        assertEquals("layers.md §5 rule 15", emptyList<String>(), violations)
    }
}
