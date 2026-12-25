package com.khangtm.pokepoke.debugtool.mock

import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MockApiViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val factory = FakeKeyValueStoreFactory()
    private val settings = MockSettings(factory)

    private val routes = listOf(
        MockRoute("GET", "v1/things", listOf(MockScenario("ok", "a.json"), MockScenario("zero", "b.json"))),
        MockRoute("POST", "v1/things", listOf(MockScenario("ok", "a.json"))),
    )

    @Test
    fun `starts switched off with the first scenario of every route`() = runTest {
        val viewModel = MockApiViewModel(settings, routes)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.enabled)
        assertEquals(routes.map { it.id }, state.routes.map { it.id })
        assertTrue(state.routes.all { it.selected == it.scenarios.first() })
    }

    @Test
    fun `saves the switch and the picked scenario`() = runTest {
        val viewModel = MockApiViewModel(settings, routes)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.onAction(MockApiUiAction.SetEnabled(true))
        viewModel.onAction(MockApiUiAction.SelectScenario("GET v1/things", "zero"))
        testScheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.enabled)
        assertEquals("zero", viewModel.uiState.value.routes.single { it.id == "GET v1/things" }.selected)
        assertEquals(MockConfig(true, mapOf("GET v1/things" to "zero")), settings.config.first())
    }

    @Test
    fun `choices saved for routes that are gone show nothing`() = runTest {
        settings.setEnabled(true)
        settings.setScenario("GET v1/me/credit", "zero")

        val viewModel = MockApiViewModel(settings)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        testScheduler.advanceUntilIdle()

        assertEquals(MockApiUiState(enabled = true, routes = emptyList()), viewModel.uiState.value)
    }
}
