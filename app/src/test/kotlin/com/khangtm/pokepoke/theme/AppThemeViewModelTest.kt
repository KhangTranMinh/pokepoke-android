package com.khangtm.pokepoke.theme

import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppThemeViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val themeId = MutableSharedFlow<AppResult<String?>>()

    @Before
    fun setMain() = Dispatchers.setMain(dispatcher)

    @After
    fun resetMain() = Dispatchers.resetMain()

    @Test
    fun `nothing is drawn until the saved theme is read, then every change is`() = runTest(dispatcher) {
        val viewModel = AppThemeViewModel { themeId }
        runCurrent()
        assertNull(viewModel.theme.value)

        themeId.emit(AppResult.Success("water"))
        runCurrent()
        assertEquals(AppTheme("water"), viewModel.theme.value)

        themeId.emit(AppResult.Success(null))
        runCurrent()
        assertEquals(AppTheme(null), viewModel.theme.value)
    }

    @Test
    fun `a storage that does not answer gives the default after half a second`() = runTest(dispatcher) {
        val viewModel = AppThemeViewModel { themeId }

        advanceTimeBy(501)

        assertEquals(AppTheme(null), viewModel.theme.value)
    }
}
