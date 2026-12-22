package com.khangtm.pokepoke.konsist

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Automated rule 12 of docs/design/layers.md §5: one use case per production file, named after it. */
class UseCaseFileRulesTest {

    /** Production files that declare a use case, with the names of those declarations. */
    private val useCaseFiles: List<Pair<KoFileDeclaration, List<String>>> by lazy {
        Konsist.scopeFromProduction().files
            .filter { "/src/main/" in it.path }
            .map { it to it.useCaseDeclarationNames() }
            .filter { (_, names) -> names.isNotEmpty() }
    }

    @Test
    fun `scope finds the use cases of the repo`() {
        // Guards against a rule that passes only because Konsist read nothing.
        val names = useCaseFiles.flatMap { it.second }
        assertTrue("Konsist found no *UseCase declaration", names.any { it.endsWith(USE_CASE_SUFFIX) })
        assertTrue("Konsist found no *UseCaseImpl declaration", names.any { it.endsWith(IMPL_SUFFIX) })
        assertTrue("Konsist found no use case under feature/", useCaseFiles.any { it.first.projectPath.startsWith("/feature/") })
        assertTrue("Konsist found no use case under business/", useCaseFiles.any { it.first.projectPath.startsWith("/business/") })
    }

    @Test
    fun `rule 12 - a production file declares one use case and is named after it`() {
        val violations = useCaseFiles.mapNotNull { (file, names) ->
            violation(file.name, names)?.let { "${file.projectPath}: $it" }
        }
        if (violations.isNotEmpty()) {
            fail("layers.md §5 rule 12: one use case per file\n" + violations.joinToString("\n") { "  - $it" })
        }
    }

    @Test
    fun `rule 12 accepts an interface an implementation or both in a well named file`() {
        assertEquals(null, violation("LoginUseCase", listOf("LoginUseCase")))
        assertEquals(null, violation("LoginUseCaseImpl", listOf("LoginUseCaseImpl")))
        assertEquals(null, violation("LoginUseCase", listOf("LoginUseCase", "LoginUseCaseImpl")))
    }

    @Test
    fun `rule 12 reports two use cases in one file and a wrong file name`() {
        assertEquals(
            "declares more than one use case: LoginUseCase, LogoutUseCase",
            violation("LoginUseCase", listOf("LoginUseCase", "LoginUseCaseImpl", "LogoutUseCase")),
        )
        assertEquals("must be named LoginUseCase.kt (declares LoginUseCase)", violation("AuthUseCases", listOf("LoginUseCase")))
        assertEquals("must be named LoginUseCaseImpl.kt (declares LoginUseCase)", violation("LoginUseCase", listOf("LoginUseCaseImpl")))
        assertEquals(
            "must be named LoginUseCase.kt (declares LoginUseCase)",
            violation("LoginUseCaseImpl", listOf("LoginUseCase", "LoginUseCaseImpl")),
        )
    }

    private fun KoFileDeclaration.useCaseDeclarationNames(): List<String> =
        (classes().map { it.name } + interfaces().map { it.name } + objects().map { it.name })
            .filter { it.endsWith(USE_CASE_SUFFIX) || it.endsWith(IMPL_SUFFIX) }

    /** Null when [fileName] (without `.kt`) may hold the use case declarations [names]. */
    private fun violation(fileName: String, names: List<String>): String? {
        val useCases = names.map { it.removeSuffix("Impl") }.distinct()
        if (useCases.size > 1) return "declares more than one use case: ${useCases.joinToString()}"
        val useCase = useCases.single()
        val expected = if (useCase in names) useCase else "${useCase}Impl"
        return if (fileName == expected) null else "must be named $expected.kt (declares $useCase)"
    }

    private companion object {
        const val USE_CASE_SUFFIX = "UseCase"
        const val IMPL_SUFFIX = "UseCaseImpl"
    }
}
