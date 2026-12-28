package com.khangtm.pokepoke.feature.credit.impl.presentation.history

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditEntry
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditReason
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import com.khangtm.pokepoke.ui.state.LoadMoreState
import com.khangtm.pokepoke.ui.translation.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class CreditHistoryScreenTest {

    private val actions = mutableListOf<CreditHistoryUiAction>()

    private fun string(id: Int, vararg args: Any): String =
        ApplicationProvider.getApplicationContext<android.content.Context>().getString(id, *args)

    private fun ComposeUiTest.show(state: CreditHistoryUiState) = setContent {
        PokeTheme { CreditHistoryScreen(state, onAction = { actions += it }, SnackbarHostState()) }
    }

    @Test
    fun `each row has its reason, amount and balance after`() = runComposeUiTest {
        show(CreditHistorySamples.items)

        onNodeWithText(string(R.string.credit_reason_admin_adjust), substring = true).assertIsDisplayed()
        onNodeWithText("+50", substring = true).assertIsDisplayed()
        onNodeWithText("-1", substring = true).assertExists()
        onNodeWithText(string(R.string.credit_balance_after, 19), substring = true).assertIsDisplayed()
    }

    @Test
    fun `an unknown reason shows Other`() = runComposeUiTest {
        val other = CreditEntry(1, 5, 5, CreditReason.OTHER, 0L)
        show(CreditHistoryUiState(CreditHistoryContent.Items(listOf(other), LoadMoreState.EndReached)))

        onNodeWithText(string(R.string.credit_reason_other), substring = true).assertIsDisplayed()
    }

    @Test
    fun `back and error retry send their actions`() = runComposeUiTest {
        show(CreditHistorySamples.error)

        onNodeWithText(string(R.string.ui_retry)).performClick()
        onNodeWithContentDescription(string(R.string.designsystem_back)).performClick()

        assertEquals(listOf(CreditHistoryUiAction.Retry, CreditHistoryUiAction.Back), actions)
    }

    @Test
    fun `the footer of a failed page retries it`() = runComposeUiTest {
        show(CreditHistorySamples.loadMoreError)

        onNodeWithText(string(R.string.ui_retry)).performClick()

        assertTrue(CreditHistoryUiAction.RetryLoadMore in actions)
    }

    @Test
    fun `the end of the list asks for more`() = runComposeUiTest {
        show(CreditHistorySamples.items.copy(content = CreditHistoryContent.Items(CreditHistorySamples.entries, LoadMoreState.Idle)))
        waitForIdle()

        assertTrue(CreditHistoryUiAction.ReachEnd in actions)
    }

    @Test
    fun `empty state`() = runComposeUiTest {
        show(CreditHistorySamples.empty)

        onNodeWithText(string(R.string.credit_empty)).assertIsDisplayed()
        assertEquals(0, onAllNodesWithText(string(R.string.ui_retry)).fetchSemanticsNodes().size)
    }

    @Test
    fun `previews provide every sample state`() {
        assertEquals(6, CreditHistoryStateProvider().values.toList().size)
    }
}
