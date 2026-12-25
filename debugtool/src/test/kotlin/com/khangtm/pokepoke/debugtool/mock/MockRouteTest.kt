package com.khangtm.pokepoke.debugtool.mock

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MockRouteTest {

    private val route = MockRoute("GET", "v1/payments/{id}", listOf(MockScenario("ok", "a.json"), MockScenario("b", "b.json")))

    @Test
    fun `a placeholder matches any non empty segment`() {
        assertTrue(route.matches("GET", listOf("v1", "payments", "42")))
        assertFalse(route.matches("GET", listOf("v1", "payments", "")))
        assertFalse(route.matches("GET", listOf("v1", "payments")))
        assertFalse(route.matches("GET", listOf("v1", "payments", "42", "x")))
        assertFalse(route.matches("POST", listOf("v1", "payments", "42")))
        assertFalse(route.matches("GET", listOf("v1", "quizzes", "42")))
    }

    @Test
    fun `the first scenario is the default`() {
        assertEquals("ok", route.scenario(null).id)
        assertEquals("b", route.scenario("b").id)
        assertEquals("ok", route.scenario("gone").id)
    }
}
