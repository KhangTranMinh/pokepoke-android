package com.khangtm.pokepoke.feature.payment.impl.presentation.topup

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasNoClickAction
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
    fun `a payment being processed is one line with nothing to press, and the packs wait`() = runComposeUiTest {
        setContent { PokeTheme { TopUpSection(processingPreviewState, actions::add) } }

        onNodeWithText("Processing payment…").assertExists().assertHasNoClickAction()
        onNodeWithText("100 credits").assertIsNotEnabled()
    }

    @Test
    fun `a plan being processed shows no line here, only packs that wait`() = runComposeUiTest {
        val plan = processingPreviewState.payment.progress.let { progress ->
            processingPreviewState.copy(
                payment = PaymentUiState(progress = progress.copy(latest = progress.latest?.copy(productId = "monthly"))),
            )
        }
        setContent { PokeTheme { TopUpSection(plan, actions::add) } }

        onNodeWithText("Processing payment…").assertDoesNotExist()
        onNodeWithText("100 credits").assertIsNotEnabled()
    }

    @Test
    fun `without a browser the error is closed with its button`() = runComposeUiTest {
        val state = topUpPreviewState.copy(payment = PaymentUiState(noBrowser = true))
        setContent { PokeTheme { TopUpSection(state, actions::add) } }

        onNodeWithText("No browser on this phone can open the payment page.").assertExists()
        onNodeWithText("OK").performClick()

        assertEquals(listOf<TopUpUiAction>(TopUpUiAction.Payment(PaymentUiAction.DismissFailure)), actions)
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
    fun `with the flag off only the processing line is left`() = runComposeUiTest {
        setContent { PokeTheme { TopUpSection(topUpOffPreviewState, actions::add) } }

        onNodeWithText("Processing payment…").assertExists()
        onNodeWithText("Top up").assertDoesNotExist()
        onNodeWithText("100 credits").assertDoesNotExist()
    }
}
