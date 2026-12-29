package com.khangtm.pokepoke.feature.payment.impl.presentation.payment.components

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentProgress
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentSuccess
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiState
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PurchaseFailure
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PurchaseDialogTest {

    private val actions = mutableListOf<PaymentUiAction>()

    private val failure = PurchaseFailure("r", "credit_300", 300, AppError.NoConnection)

    private fun ComposeUiTest.show(state: PaymentUiState) =
        setContent { PokeTheme { PurchaseDialog(state, actions::add) } }

    @Test
    fun `an error that can be retried has Retry and Cancel`() = runComposeUiTest {
        show(PaymentUiState(failure = failure))

        onNodeWithText("Couldn't start the payment").assertExists()
        onNodeWithText("Retry").performClick()
        onNodeWithText("Cancel").performClick()

        assertEquals(listOf(PaymentUiAction.RetryPurchase, PaymentUiAction.DismissFailure), actions)
    }

    @Test
    fun `no browser has only OK`() = runComposeUiTest {
        show(PaymentUiState(noBrowser = true))

        onNodeWithText("No browser on this phone can open the payment page.").assertExists()
        onNodeWithText("Retry").assertDoesNotExist()
        onNodeWithText("OK").performClick()

        assertEquals(listOf<PaymentUiAction>(PaymentUiAction.DismissFailure), actions)
    }

    @Test
    fun `a success comes first`() = runComposeUiTest {
        val success = PaymentSuccess("p", "credit_300", 300, 420)
        show(PaymentUiState(failure = failure, progress = PaymentProgress(success = success)))

        onNode(isDialog()).assertDoesNotExist()
    }
}
