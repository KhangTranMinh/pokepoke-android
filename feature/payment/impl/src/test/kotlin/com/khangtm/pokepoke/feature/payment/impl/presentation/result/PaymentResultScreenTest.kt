package com.khangtm.pokepoke.feature.payment.impl.presentation.result

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentSuccess
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PaymentResultScreenTest {

    private val actions = mutableListOf<PaymentResultUiAction>()

    private fun ComposeUiTest.show(success: PaymentSuccess?) =
        setContent { PokeTheme { PaymentResultScreen(PaymentResultUiState(success), actions::add) } }

    @Test
    fun `a pack says what was added and the new balance, and OK closes it`() = runComposeUiTest {
        show(PaymentSuccess("p", "credit_300", 300, 420))

        onNodeWithText("Payment successful").assertExists()
        onNodeWithText("300 credits added. New balance: 420.").assertExists()
        onNodeWithText("OK").performClick()

        assertEquals(listOf<PaymentResultUiAction>(PaymentResultUiAction.Dismiss), actions)
    }

    @Test
    fun `without the number of credits only the balance is said`() = runComposeUiTest {
        show(PaymentSuccess("p", "credit_300", null, 420))

        onNodeWithText("New balance: 420.").assertExists()
    }

    @Test
    fun `without the balance only the credits are said`() = runComposeUiTest {
        show(PaymentSuccess("p", "credit_300", 300, null))

        onNodeWithText("300 credits added.").assertExists()
    }

    @Test
    fun `with neither there is only the title and OK`() = runComposeUiTest {
        show(PaymentSuccess("p", "credit_300", null, null))

        onNodeWithText("Payment successful").assertExists()
        onNodeWithText("OK").assertExists()
        onNodeWithText("New balance", substring = true).assertDoesNotExist()
        onNodeWithText("credits added", substring = true).assertDoesNotExist()
    }

    @Test
    fun `a plan is named`() = runComposeUiTest {
        show(PaymentSuccess("p", "yearly", null, null))

        onNodeWithText("You are now on the Yearly plan.").assertExists()
    }

    @Test
    fun `without a success there is no dialog`() = runComposeUiTest {
        show(null)

        onNode(isDialog()).assertDoesNotExist()
    }
}
