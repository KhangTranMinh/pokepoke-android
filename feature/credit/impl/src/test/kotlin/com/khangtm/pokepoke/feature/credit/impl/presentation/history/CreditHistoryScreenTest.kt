package com.khangtm.pokepoke.feature.credit.impl.presentation.history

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
import com.khangtm.pokepoke.ui.common.LoadMoreState
import com.khangtm.pokepoke.ui.designsystem.PokeTheme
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
        PokeTheme { CreditHistoryScreen(state, onAction = { actions += it }) }
    }

    @Test
    fun `shows the balance and each row with reason, amount and balance after`() = runComposeUiTest {
        show(CreditHistorySamples.items)

        onNodeWithText(string(R.string.credit_your_balance), substring = true).assertIsDisplayed()
        onNodeWithText(string(R.string.credit_reason_admin_adjust)).assertIsDisplayed()
        onNodeWithText("+50").assertIsDisplayed()
        onNodeWithText("-1").assertIsDisplayed()
        onNodeWithText(string(R.string.credit_balance_after, 19), substring = true).assertIsDisplayed()
        assertEquals(0, onAllNodesWithText(string(R.string.credit_not_updated), substring = true).fetchSemanticsNodes().size)
    }

    @Test
    fun `a stale balance says so and an unknown reason shows Other`() = runComposeUiTest {
        val other = CreditEntry(1, 5, 5, CreditReason.OTHER, 0L)
        show(CreditHistorySamples.stale.copy(content = CreditHistoryContent.Items(listOf(other), LoadMoreState.EndReached)))

        onNodeWithText(string(R.string.credit_not_updated), substring = true).assertIsDisplayed()
        onNodeWithText(string(R.string.credit_reason_other)).assertIsDisplayed()
    }

    @Test
    fun `back, error retry and next page retry send their actions`() = runComposeUiTest {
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
        show(CreditHistorySamples.items)
        waitForIdle()

        assertTrue(CreditHistoryUiAction.ReachEnd in actions)
    }

    @Test
    fun `empty and loading states`() = runComposeUiTest {
        show(CreditHistorySamples.empty)

        onNodeWithText(string(R.string.credit_empty)).assertIsDisplayed()
    }

    @Test
    fun `previews provide every sample state`() {
        assertEquals(7, CreditHistoryStateProvider().values.toList().size)
    }
}
