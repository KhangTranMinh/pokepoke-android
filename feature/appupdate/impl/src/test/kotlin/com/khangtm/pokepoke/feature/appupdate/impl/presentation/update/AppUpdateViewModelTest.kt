package com.khangtm.pokepoke.feature.appupdate.impl.presentation.update

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.appupdate.impl.domain.usecase.AppUpdateStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppUpdateViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val status = MutableStateFlow<AppUpdateStatus>(AppUpdateStatus.UpToDate)
    private val dismissed = mutableListOf<String>()
    private var refreshes = 0
    private var refreshResult: AppResult<Unit> = AppResult.Success(Unit)

    private fun viewModel() = AppUpdateViewModel(
        { status.map { AppResult.Success(it) } },
        {
            refreshes++
            refreshResult
        },
        {
            dismissed += it
            AppResult.Success(Unit)
        },
    )

    @Test
    fun `asks for the config once at start and ignores a failure`() = runTest(main.testDispatcher) {
        refreshResult = AppResult.Failure(AppError.NoConnection)

        val viewModel = viewModel()
        advanceUntilIdle()

        assertEquals(1, refreshes)
        assertEquals(AppUpdateUiState(), viewModel.uiState.value)
    }

    @Test
    fun `follows the status`() = runTest(main.testDispatcher) {
        val viewModel = viewModel()

        status.value = AppUpdateStatus.Available("1.7.0", "https://x")
        advanceUntilIdle()
        assertEquals(AppUpdateUiState(availableVersion = "1.7.0", updateUrl = "https://x"), viewModel.uiState.value)

        status.value = AppUpdateStatus.Required(null)
        advanceUntilIdle()
        assertEquals(AppUpdateUiState(isRequired = true), viewModel.uiState.value)
    }

    @Test
    fun `dismissing hides the banner at once and remembers its version`() = runTest(main.testDispatcher) {
        status.value = AppUpdateStatus.Available("1.7.0", null)
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onAction(AppUpdateUiAction.DismissBanner)

        assertEquals(AppUpdateUiState(), viewModel.uiState.value)
        advanceUntilIdle()
        assertEquals(listOf("1.7.0"), dismissed)
    }

    @Test
    fun `the blocking screen cannot be dismissed`() = runTest(main.testDispatcher) {
        status.value = AppUpdateStatus.Required("https://x")
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onAction(AppUpdateUiAction.DismissBanner)
        advanceUntilIdle()

        assertEquals(AppUpdateUiState(isRequired = true, updateUrl = "https://x"), viewModel.uiState.value)
        assertEquals(emptyList<String>(), dismissed)
    }
}
