package com.khangtm.pokepoke.ui.designsystem.component.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import com.khangtm.pokepoke.ui.state.LoadMoreState
import com.khangtm.pokepoke.ui.translation.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class StateComponentsTest {

    private fun string(id: Int, vararg args: Any): String =
        ApplicationProvider.getApplicationContext<android.content.Context>().getString(id, *args)

    // ---- ErrorState ----

    @Test
    fun `ErrorState shows title and message for every AppError`() {
        val cases = listOf(
            AppError.NoConnection to (R.string.ui_error_no_connection_title to string(R.string.ui_error_no_connection_message)),
            AppError.NotFound to (R.string.ui_error_not_found_title to string(R.string.ui_error_not_found_message)),
            AppError.Server(503) to (R.string.ui_error_server_title to string(R.string.ui_error_server_message, 503)),
            AppError.Unknown() to (R.string.ui_error_unknown_title to string(R.string.ui_error_unknown_message)),
        )
        cases.forEach { (error, expected) ->
            runComposeUiTest {
                setContent { PokeTheme { ErrorState(error = error, onRetry = {}) } }
                onNodeWithText(string(expected.first)).assertIsDisplayed()
                onNodeWithText(expected.second).assertIsDisplayed()
            }
        }
    }

    @Test
    fun `ErrorState retry calls onRetry`() = runComposeUiTest {
        var retries = 0
        setContent { PokeTheme { ErrorState(error = AppError.NoConnection, onRetry = { retries++ }) } }

        onNodeWithText(string(R.string.ui_retry)).performClick()
        assertEquals(1, retries)
    }

    @Test
    @Config(qualifiers = "vi")
    fun `ErrorState is localized in Vietnamese`() = runComposeUiTest {
        setContent { PokeTheme { ErrorState(error = AppError.Server(500), onRetry = {}) } }

        onNodeWithText("Lỗi máy chủ").assertIsDisplayed()
        onNodeWithText("Máy chủ gặp sự cố (500).").assertIsDisplayed()
        onNodeWithText("Thử lại").assertIsDisplayed()
    }

    // ---- EmptyState ----

    @Test
    fun `EmptyState shows action only when both text and callback are given`() = runComposeUiTest {
        var actions = 0
        var withAction by mutableStateOf(false)
        setContent {
            PokeTheme {
                EmptyState(
                    title = "Empty",
                    message = "Nothing",
                    actionText = "Do it",
                    onAction = if (withAction) ({ actions++ }) else null,
                )
            }
        }

        onNodeWithText("Empty").assertIsDisplayed()
        onNodeWithText("Nothing").assertIsDisplayed()
        onNodeWithText("Do it").assertDoesNotExist()
        withAction = true
        onNodeWithText("Do it").performClick()
        assertEquals(1, actions)
    }

    // ---- OfflineBanner / LoadingState ----

    @Test
    fun `OfflineBanner shows the offline text`() = runComposeUiTest {
        setContent { PokeTheme { OfflineBanner() } }
        onNodeWithText(string(R.string.ui_offline_banner)).assertIsDisplayed()
    }

    @Test
    fun `LoadingState shows a progress indicator`() = runComposeUiTest {
        setContent { PokeTheme { LoadingState() } }
        onNodeWithContentDescription(string(R.string.ui_loading)).assertIsDisplayed()
    }

    // ---- LoadMoreFooter ----

    @Test
    fun `LoadMoreFooter Idle and EndReached render nothing`() {
        listOf(LoadMoreState.Idle, LoadMoreState.EndReached).forEach { state ->
            runComposeUiTest {
                setContent { PokeTheme { LoadMoreFooter(state = state, onRetry = {}) } }
                onNodeWithContentDescription(string(R.string.ui_loading)).assertDoesNotExist()
                onNodeWithText(string(R.string.ui_load_more_error)).assertDoesNotExist()
                onNodeWithText(string(R.string.ui_retry)).assertDoesNotExist()
            }
        }
    }

    @Test
    fun `LoadMoreFooter Loading shows progress`() = runComposeUiTest {
        setContent { PokeTheme { LoadMoreFooter(state = LoadMoreState.Loading, onRetry = {}) } }
        onNodeWithContentDescription(string(R.string.ui_loading)).assertIsDisplayed()
    }

    @Test
    fun `LoadMoreFooter Error shows text and retry calls onRetry`() = runComposeUiTest {
        var retries = 0
        setContent {
            PokeTheme { LoadMoreFooter(state = LoadMoreState.Error(AppError.NoConnection), onRetry = { retries++ }) }
        }

        onNodeWithText(string(R.string.ui_load_more_error)).assertIsDisplayed()
        onNodeWithText(string(R.string.ui_retry)).performClick()
        assertEquals(1, retries)
    }

    @Test
    fun `ErrorState shows the text of the server error code`() = runComposeUiTest {
        setContent { PokeTheme { ErrorState(error = AppError.Server(429, "rate_limited"), onRetry = {}) } }
        onNodeWithText(string(R.string.error_rate_limited_title)).assertIsDisplayed()
        onNodeWithText(string(R.string.error_rate_limited_message)).assertIsDisplayed()
    }
}
