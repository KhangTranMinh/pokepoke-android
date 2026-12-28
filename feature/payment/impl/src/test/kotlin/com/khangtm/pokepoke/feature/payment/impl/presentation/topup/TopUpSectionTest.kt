package com.khangtm.pokepoke.feature.payment.impl.presentation.topup

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiState
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class TopUpSectionTest {

    private val actions = mutableListOf<TopUpUiAction>()

    @Test
    fun `a pack is bought by pressing it`() = runComposeUiTest {
        setContent { PokeTheme { TopUpSection(topUpPreviewState, actions::add) } }

        onNodeWithText("300 credits").performClick()

        assertEquals(listOf<TopUpUiAction>(TopUpUiAction.Payment(PaymentUiAction.Buy("credit_300"))), actions)
    }

    @Test
    fun `an unfinished payment can be continued and checked`() = runComposeUiTest {
        setContent { PokeTheme { TopUpSection(unfinishedPreviewState, actions::add) } }

        onNodeWithText("The card was declined.").assertExists()
        onNodeWithText("Continue payment").performClick()
        onNodeWithText("Check again").performClick()

        assertEquals(listOf(TopUpUiAction.Payment(PaymentUiAction.ContinuePayment), TopUpUiAction.Payment(PaymentUiAction.CheckAgain)), actions)
    }

    @Test
    fun `packs cannot be bought while the page is open`() = runComposeUiTest {
        setContent { PokeTheme { TopUpSection(topUpPreviewState.copy(payment = PaymentUiState(isPageOpen = true)), actions::add) } }

        onNodeWithText("100 credits").assertIsNotEnabled()
    }

    @Test
    fun `the result is dismissed`() = runComposeUiTest {
        setContent { PokeTheme { TopUpSection(succeededPreviewState, actions::add) } }

        onNodeWithText("New balance: 420").assertExists()
        onNodeWithText("OK").performClick()

        assertEquals(listOf<TopUpUiAction>(TopUpUiAction.Payment(PaymentUiAction.DismissResult)), actions)
    }

    @Test
    fun `with the flag off only the unfinished payment is left`() = runComposeUiTest {
        setContent { PokeTheme { TopUpSection(topUpOffPreviewState, actions::add) } }

        onNodeWithText("Continue payment").assertExists()
        onNodeWithText("Top up").assertDoesNotExist()
        onNodeWithText("100 credits").assertDoesNotExist()
    }
}
