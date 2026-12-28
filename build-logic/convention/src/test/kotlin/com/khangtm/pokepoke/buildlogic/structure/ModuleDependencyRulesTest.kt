package com.khangtm.pokepoke.buildlogic.structure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModuleDependencyRulesTest {

    private fun violations(module: String, vararg deps: String) =
        ModuleDependencyRules.violations(RealStructure.structure.rules, module, deps.toList())

    @Test
    fun `app may depend on impl and debugtool`() {
        assertTrue(violations(":app", ":feature:home:impl", ":debugtool", ":core:common-kotlin").isEmpty())
    }

    @Test
    fun `non app module must not depend on another impl`() {
        val result = violations(":feature:details:impl", ":feature:home:impl")
        assertEquals(1, result.size)
        assertTrue(result.single().contains(":feature:details:impl"))
        assertTrue(result.single().contains(":feature:home:impl"))
    }

    @Test
    fun `non app module must not depend on debugtool`() {
        assertEquals(1, violations(":feature:home:impl", ":debugtool").size)
    }

    @Test
    fun `core must not depend on business or feature`() {
        assertEquals(3, violations(":core:network", ":business:pokemon:api", ":business:pokemon:impl", ":feature:home:api").size)
        assertTrue(violations(":core:network", ":core:common-kotlin", ":core:connectivity").isEmpty())
    }

    @Test
    fun `core must not depend on ui app or debugtool`() {
        assertEquals(1, violations(":core:network", ":ui:translation").size)
        assertEquals(1, violations(":core:network", ":ui:state").size)
        assertEquals(1, violations(":core:network", ":ui:designsystem").size)
        assertEquals(1, violations(":core:network", ":app").size)
        assertEquals(1, violations(":core:network", ":debugtool").size)
        assertTrue(violations(":core:network", ":ui:translation").single().contains(":core is shared code"))
    }

    @Test
    fun `business must not depend on ui`() {
        assertEquals(1, violations(":business:pokemon:impl", ":ui:translation").size)
        assertEquals(1, violations(":business:pokemon:api", ":ui:state").size)
        assertTrue(violations(":business:pokemon:api", ":ui:state").single().contains(":business must not depend on :ui or :feature"))
    }

    @Test
    fun `feature impl may depend on ui modules`() {
        assertTrue(violations(":feature:home:impl", ":ui:state", ":ui:designsystem", ":ui:translation").isEmpty())
    }

    @Test
    fun `business must not depend on feature but may depend on core`() {
        assertEquals(1, violations(":business:pokemon:impl", ":feature:home:api").size)
        assertEquals(1, violations(":business:pokemon:api", ":feature:home:api").size)
        assertTrue(violations(":business:pokemon:impl", ":business:pokemon:api", ":core:network", ":core:connectivity").isEmpty())
        assertTrue(violations(":business:pokemon:api", ":core:common-kotlin").isEmpty())
    }

    @Test
    fun `only app may depend on business impl`() {
        assertTrue(violations(":app", ":business:pokemon:impl", ":business:pokemon:api").isEmpty())
        val result = violations(":feature:home:impl", ":business:pokemon:impl")
        assertEquals(1, result.size)
        assertTrue(result.single().contains(":business:pokemon:impl"))
        assertEquals(1, violations(":business:pokemon:api", ":business:pokemon:impl").size)
        assertEquals(1, violations(":debugtool", ":business:pokemon:impl").size)
        assertTrue(violations(":feature:home:impl", ":business:pokemon:api").isEmpty())
    }

    @Test
    fun `debugtool must not depend on business or feature`() {
        assertEquals(3, violations(":debugtool", ":business:pokemon:api", ":business:pokemon:impl", ":feature:home:api").size)
        assertTrue(violations(":debugtool", ":core:common-kotlin").isEmpty())
    }

    @Test
    fun `core testing must not depend on impl`() {
        assertEquals(1, violations(":core:testing", ":core:storage:impl").size)
    }

    @Test
    fun `translation must not depend on any module`() {
        assertEquals(2, violations(":ui:translation", ":core:common-kotlin", ":feature:home:api").size)
        assertTrue(violations(":ui:translation").isEmpty())
    }

    @Test
    fun `konsist must not depend on any module`() {
        assertEquals(2, violations(":konsist", ":core:common-kotlin", ":feature:home:impl").size)
        assertTrue(violations(":konsist").isEmpty())
    }

    @Test
    fun `ui feature app and debugtool may depend on translation`() {
        listOf(":app", ":ui:state", ":ui:designsystem", ":feature:home:impl", ":debugtool").forEach {
            assertTrue(it, violations(it, ":ui:translation").isEmpty())
        }
    }

    @Test
    fun `impl may depend on its own api`() {
        assertTrue(violations(":feature:home:impl", ":feature:home:api", ":business:pokemon:api").isEmpty())
    }

    @Test
    fun `message contains the reason from structure toml`() {
        val message = violations(":feature:favourite:impl", ":feature:home:impl").single()
        assertTrue(message, message.contains("only :app may depend on :impl / :debugtool"))
        assertTrue(violations(":core:network", ":feature:home:api").single().contains(":core is shared code"))
    }

    @Test
    fun `except removes a module from a rule`() {
        val rules = listOf(ArchitectureRule(listOf("**"), listOf(":app", ":core:**"), listOf(":x"), "r"))
        assertTrue(ModuleDependencyRules.violations(rules, ":app", listOf(":x")).isEmpty())
        assertTrue(ModuleDependencyRules.violations(rules, ":core:network", listOf(":x")).isEmpty())
        assertEquals(1, ModuleDependencyRules.violations(rules, ":feature:a", listOf(":x")).size)
    }

    @Test
    fun `a module depending on itself is ignored and duplicates are reported once`() {
        assertTrue(violations(":feature:home:impl", ":feature:home:impl").isEmpty())
        assertEquals(1, violations(":core:network", ":feature:home:api", ":feature:home:api").size)
    }
}
