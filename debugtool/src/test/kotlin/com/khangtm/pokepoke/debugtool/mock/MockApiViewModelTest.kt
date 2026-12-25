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

    @Test
    fun `starts switched off with the first scenario of every route`() = runTest {
        val viewModel = MockApiViewModel(settings)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.enabled)
        assertEquals(MOCK_ROUTES.map { it.id }, state.routes.map { it.id })
        assertTrue(state.routes.all { it.selected == it.scenarios.first() })
    }

    @Test
    fun `saves the switch and the picked scenario`() = runTest {
        val viewModel = MockApiViewModel(settings)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.onAction(MockApiUiAction.SetEnabled(true))
        viewModel.onAction(MockApiUiAction.SelectScenario("GET v1/me/credit", "zero"))
        testScheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.enabled)
        assertEquals("zero", viewModel.uiState.value.routes.single { it.id == "GET v1/me/credit" }.selected)
        assertEquals(MockConfig(true, mapOf("GET v1/me/credit" to "zero")), settings.config.first())
    }
}
