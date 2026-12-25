package com.khangtm.pokepoke.debugtool.featureflag

import app.cash.turbine.test
import com.khangtm.pokepoke.core.storage.api.FakeKeyValueStoreFactory
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FeatureFlagsViewModelTest {

    @get:Rule
    val main = MainDispatcherRule(UnconfinedTestDispatcher())

    private val factory = FakeKeyValueStoreFactory()
    private val saved = factory.create("feature_flags")
    private val overrides = factory.create("feature_flag_overrides")

    private fun viewModel() = FeatureFlagsViewModel(FeatureFlagSettings(factory))

    @Test
    fun `lists the flags the app saved and forces them on, off or back to the server`() = runTest(main.testDispatcher) {
        saved.putBoolean("quiz", false)
        saved.putBoolean("chatbot", true)
        val viewModel = viewModel()

        viewModel.uiState.test {
            assertEquals(listOf(FlagState("chatbot", true, null), FlagState("quiz", false, null)), awaitItem().flags)

            viewModel.onAction(FeatureFlagsUiAction.Force("quiz", true))
            assertEquals(FlagState("quiz", false, true), awaitItem().flags.last())
            assertEquals(true, overrides.observeBoolean("quiz").first())

            viewModel.onAction(FeatureFlagsUiAction.Force("quiz", false))
            assertEquals(FlagState("quiz", false, false), awaitItem().flags.last())

            viewModel.onAction(FeatureFlagsUiAction.Force("quiz", null))
            assertEquals(FlagState("quiz", false, null), awaitItem().flags.last())
            assertEquals(null, overrides.observeBoolean("quiz").first())
        }
    }

    @Test
    fun `a forced flag the app has not loaded is still listed, so it can be removed`() = runTest(main.testDispatcher) {
        overrides.putBoolean("quiz", true)

        viewModel().uiState.test {
            assertEquals(listOf(FlagState("quiz", null, true)), awaitItem().flags)
        }
    }
}
