package com.khangtm.pokepoke.feature.credit.impl.presentation.credit

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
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
@Config(qualifiers = ScreenshotDevices.PHONE)
class CreditScreenTest {

    private val actions = mutableListOf<CreditUiAction>()

    private fun string(id: Int, vararg args: Any): String =
        ApplicationProvider.getApplicationContext<android.content.Context>().getString(id, *args)

    private fun ComposeUiTest.show(state: CreditUiState, topUp: (@Composable () -> Unit)? = null) = setContent {
        PokeTheme { CreditScreen(state, onAction = { actions += it }, topUp = topUp) }
    }

    @Test
    fun `shows the balance, and the history row opens the history`() = runComposeUiTest {
        show(CreditSamples.balance)

        onNodeWithText(string(R.string.credit_your_balance), substring = true).assertIsDisplayed()
        onNodeWithText(string(R.string.credit_not_updated), substring = true).assertDoesNotExist()
        onNodeWithText(string(R.string.credit_history_title)).performClick()
        onNodeWithContentDescription(string(R.string.designsystem_back)).performClick()

        assertEquals(listOf(CreditUiAction.OpenHistory, CreditUiAction.Back), actions)
    }

    @Test
    fun `a stale balance says so`() = runComposeUiTest {
        show(CreditSamples.stale)

        onNodeWithText(string(R.string.credit_not_updated), substring = true).assertIsDisplayed()
    }

    @Test
    fun `the top-up part brings the simulated notice, and without the flag there is only that part`() = runComposeUiTest {
        var state by mutableStateOf(CreditSamples.balance)
        var topUp by mutableStateOf<(@Composable () -> Unit)?>(null)
        setContent { PokeTheme { CreditScreen(state, onAction = {}, topUp = topUp) } }

        onNodeWithText(string(R.string.payment_simulated_subtitle)).assertDoesNotExist()

        state = CreditSamples.balanceOff
        topUp = { Text("packs") }
        waitForIdle()
        onNodeWithText(string(R.string.payment_simulated_subtitle)).assertIsDisplayed()
        onNodeWithText("packs").assertIsDisplayed()
        onNodeWithText(string(R.string.credit_history_title)).assertDoesNotExist()
        onNodeWithText(string(R.string.credit_your_balance)).assertDoesNotExist()
    }

    @Test
    fun `previews provide every sample state`() {
        assertEquals(3, CreditStateProvider().values.toList().size)
    }
}
