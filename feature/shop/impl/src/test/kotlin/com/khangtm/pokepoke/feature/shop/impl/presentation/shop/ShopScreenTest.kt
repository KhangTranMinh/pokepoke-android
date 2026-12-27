package com.khangtm.pokepoke.feature.shop.impl.presentation.shop

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.PaymentUiState
import com.khangtm.pokepoke.ui.designsystem.PokeTheme
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class ShopScreenTest {

    private val actions = mutableListOf<ShopUiAction>()

    @Test
    fun `a pack is bought by pressing it`() = runComposeUiTest {
        setContent { PokeTheme { ShopScreen(shopPreviewState, actions::add) } }

        onNodeWithText("300 credits").performClick()

        assertEquals(listOf<ShopUiAction>(ShopUiAction.Payment(PaymentUiAction.Buy("credit_300"))), actions)
    }

    @Test
    fun `an unfinished payment can be continued and checked`() = runComposeUiTest {
        setContent { PokeTheme { ShopScreen(unfinishedPreviewState, actions::add) } }

        onNodeWithText("The card was declined.").assertExists()
        onNodeWithText("Continue payment").performClick()
        onNodeWithText("Check again").performClick()

        assertEquals(listOf(ShopUiAction.Payment(PaymentUiAction.ContinuePayment), ShopUiAction.Payment(PaymentUiAction.CheckAgain)), actions)
    }

    @Test
    fun `packs cannot be bought while the page is open`() = runComposeUiTest {
        setContent { PokeTheme { ShopScreen(shopPreviewState.copy(payment = PaymentUiState(isPageOpen = true)), actions::add) } }

        onNodeWithText("100 credits").assertIsNotEnabled()
    }

    @Test
    fun `the result is dismissed`() = runComposeUiTest {
        setContent { PokeTheme { ShopScreen(succeededPreviewState, actions::add) } }

        onNodeWithText("New balance: 420").assertExists()
        onNodeWithText("OK").performScrollTo().performClick()

        assertEquals(listOf<ShopUiAction>(ShopUiAction.Payment(PaymentUiAction.DismissResult)), actions)
    }

    @Test
    fun `the way to the plans is there while their flag is on`() = runComposeUiTest {
        setContent { PokeTheme { ShopScreen(shopPreviewState.copy(showSubscription = true), actions::add) } }

        onNodeWithText("Subscription").performClick()

        assertEquals(listOf<ShopUiAction>(ShopUiAction.OpenSubscription), actions)
    }

    @Test
    fun `the way to the history is there, with or without plans`() = runComposeUiTest {
        setContent { PokeTheme { ShopScreen(shopPreviewState, actions::add) } }

        onNodeWithText("Transaction history").performClick()

        assertEquals(listOf<ShopUiAction>(ShopUiAction.OpenTransactions), actions)
    }
}
