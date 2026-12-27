package com.khangtm.pokepoke.feature.shop.impl.presentation.shop

import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.shop.impl.FakeShopApi
import com.khangtm.pokepoke.feature.shop.impl.ShopHarness
import com.khangtm.pokepoke.feature.shop.impl.domain.model.PaymentFailure
import com.khangtm.pokepoke.feature.shop.impl.domain.model.PaymentStatus
import com.khangtm.pokepoke.feature.shop.impl.signedIn
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.MAX_PROCESSING_POLLS
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.POLL_INTERVAL_MILLIS
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.PaymentUiAction
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ShopViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val shop = ShopHarness()

    private val viewModels = mutableListOf<ShopViewModel>()

    /** The screens are closed at the end: a page left open would be asked about for ever. */
    private fun test(block: suspend TestScope.() -> Unit) = runTest(mainDispatcher.testDispatcher) {
        try {
            block()
        } finally {
            viewModels.forEach { it.viewModelScope.cancel() }
            viewModels.clear()
        }
    }

    private fun TestScope.open(harness: ShopHarness = shop): ShopViewModel =
        harness.viewModel().also {
            viewModels += it
            it.onAction(ShopUiAction.Resumed)
            runCurrent()
        }

    private fun TestScope.send(viewModel: ShopViewModel, action: ShopUiAction) {
        viewModel.onAction(action)
        runCurrent()
    }

    /** Buy, and the screen opens the page. */
    private fun TestScope.buy(viewModel: ShopViewModel, isOpen: Boolean = true) {
        send(viewModel, ShopUiAction.Payment(PaymentUiAction.Buy("credit_300")))
        assertEquals("https://pay.example/pay-1", viewModel.uiState.value.payment.checkoutUrl)
        send(viewModel, ShopUiAction.Payment(PaymentUiAction.CheckoutOpened(isOpen)))
    }

    private fun TestScope.wait(millis: Long) {
        advanceTimeBy(millis)
        runCurrent()
    }

    @Test
    fun `the packs and the balance are shown, and nothing is asked without a payment`() = test {
        val viewModel = open()

        val state = viewModel.uiState.value
        assertEquals(listOf(100, 300), (state.packs as ShopPacks.Loaded).packs.map { it.credits })
        assertEquals(120, state.balance?.balance)
        assertNull(state.payment.progress.pending)
        assertTrue(shop.api.asked.isEmpty())
    }

    @Test
    fun `no balance while its flag is off`() = test {
        shop.balanceFlag.value = false

        assertNull(open().uiState.value.balance)
    }

    @Test
    fun `packs that cannot be loaded can be asked for again`() = test {
        shop.api.failWith = FakeShopApi.offline
        val viewModel = open()
        assertEquals(ShopPacks.Error(AppError.NoConnection), viewModel.uiState.value.packs)

        shop.api.failWith = null
        send(viewModel, ShopUiAction.Reload)

        assertTrue(viewModel.uiState.value.packs is ShopPacks.Loaded)
    }

    @Test
    fun `two presses create one payment, saved before its page opens`() = test {
        val viewModel = open()

        viewModel.onAction(ShopUiAction.Payment(PaymentUiAction.Buy("credit_300")))
        viewModel.onAction(ShopUiAction.Payment(PaymentUiAction.Buy("credit_300")))
        viewModel.onAction(ShopUiAction.Payment(PaymentUiAction.Buy("credit_100")))
        runCurrent()
        send(viewModel, ShopUiAction.Payment(PaymentUiAction.Buy("credit_300")))

        assertEquals(listOf("credit_300"), shop.api.created.map { it.productId })
        assertEquals("pay-1", shop.repository.getPending("u1").let { (it as com.khangtm.pokepoke.core.common.DataResult.Success).value?.paymentId })
        assertFalse(viewModel.uiState.value.payment.canBuy)
    }

    @Test
    fun `a retry sends the same requestId, a new press a new one`() = test {
        val viewModel = open()
        shop.api.failWith = FakeShopApi.offline
        send(viewModel, ShopUiAction.Payment(PaymentUiAction.Buy("credit_300")))
        assertEquals(AppError.NoConnection, viewModel.uiState.value.payment.failure?.error)

        send(viewModel, ShopUiAction.Payment(PaymentUiAction.RetryPurchase))
        shop.api.failWith = null
        send(viewModel, ShopUiAction.Payment(PaymentUiAction.RetryPurchase))

        assertEquals(1, shop.api.created.map { it.requestId }.distinct().size)
        assertNull(viewModel.uiState.value.payment.failure)
        send(viewModel, ShopUiAction.Payment(PaymentUiAction.CheckoutOpened(true)))
        send(viewModel, ShopUiAction.Resumed)
        send(viewModel, ShopUiAction.Payment(PaymentUiAction.Buy("credit_300")))
        assertNotEquals(shop.api.created.first().requestId, shop.api.created.last().requestId)
    }

    @Test
    fun `while the page is open the server is asked until the payment succeeds`() = test {
        val viewModel = open()
        buy(viewModel)

        wait(2 * POLL_INTERVAL_MILLIS)
        assertEquals(2, shop.api.asked.size)
        shop.api.status = "succeeded"
        wait(POLL_INTERVAL_MILLIS)
        wait(10 * POLL_INTERVAL_MILLIS)

        val progress = viewModel.uiState.value.payment.progress
        assertEquals(PaymentStatus.SUCCEEDED, progress.result?.status)
        assertEquals(420, progress.result?.creditBalance)
        assertNull(progress.pending)
        assertEquals(1, shop.creditRefreshes)
        assertEquals(3, shop.api.asked.size)

        send(viewModel, ShopUiAction.Payment(PaymentUiAction.DismissResult))
        assertNull(viewModel.uiState.value.payment.progress.result)
    }

    @Test
    fun `a closed page means nothing - the server is asked once and the payment is not finished`() = test {
        val viewModel = open()
        buy(viewModel)
        shop.api.failureCode = "card_declined"

        send(viewModel, ShopUiAction.Resumed)
        wait(10 * POLL_INTERVAL_MILLIS)

        val state = viewModel.uiState.value
        assertEquals(1, shop.api.asked.size)
        assertEquals(PaymentStatus.PENDING, state.payment.progress.latest?.status)
        assertEquals(PaymentFailure.CARD_DECLINED, state.payment.progress.latest?.failure)
        assertEquals("pay-1", state.payment.progress.pending?.paymentId)
        assertTrue(state.payment.canBuy)

        send(viewModel, ShopUiAction.Payment(PaymentUiAction.ContinuePayment))
        assertEquals("https://pay.example/pay-1", viewModel.uiState.value.payment.checkoutUrl)
    }

    @Test
    fun `canceled and expired end the payment without touching the balance`() {
        listOf("canceled" to PaymentStatus.CANCELED, "expired" to PaymentStatus.EXPIRED).forEach { (status, expected) ->
            val harness = ShopHarness()
            test {
                val viewModel = open(harness)
                buy(viewModel)
                harness.api.status = status

                send(viewModel, ShopUiAction.Resumed)
                wait(5 * POLL_INTERVAL_MILLIS)

                assertEquals(expected, viewModel.uiState.value.payment.progress.result?.status)
                assertNull(viewModel.uiState.value.payment.progress.pending)
                assertEquals(1, harness.api.asked.size)
                assertEquals(0, harness.creditRefreshes)
            }
        }
    }

    @Test
    fun `processing is asked for 60 seconds, then only on check again`() = test {
        val viewModel = open()
        buy(viewModel)
        shop.api.status = "processing"

        send(viewModel, ShopUiAction.Resumed)
        wait(MAX_PROCESSING_POLLS * POLL_INTERVAL_MILLIS)
        val after60Seconds = shop.api.asked.size
        wait(10 * POLL_INTERVAL_MILLIS)

        assertEquals(1 + MAX_PROCESSING_POLLS, after60Seconds)
        assertEquals(after60Seconds, shop.api.asked.size)
        assertFalse(viewModel.uiState.value.payment.canBuy)

        shop.api.status = "succeeded"
        send(viewModel, ShopUiAction.Payment(PaymentUiAction.CheckAgain))
        assertEquals(PaymentStatus.SUCCEEDED, viewModel.uiState.value.payment.progress.result?.status)
    }

    @Test
    fun `processing also stops after 60 seconds with the page still open`() = test {
        val viewModel = open()
        buy(viewModel)
        shop.api.status = "processing"

        wait(40 * POLL_INTERVAL_MILLIS)

        // The first answer, then MAX_PROCESSING_POLLS more.
        assertEquals(1 + MAX_PROCESSING_POLLS, shop.api.asked.size)
    }

    @Test
    fun `no browser - a message, the payment is kept and can be continued`() = test {
        val viewModel = open()

        buy(viewModel, isOpen = false)
        wait(5 * POLL_INTERVAL_MILLIS)

        val state = viewModel.uiState.value
        assertTrue(state.payment.noBrowser)
        assertFalse(state.payment.isPageOpen)
        assertEquals("pay-1", state.payment.progress.pending?.paymentId)
        assertTrue(shop.api.asked.isEmpty())
        send(viewModel, ShopUiAction.Payment(PaymentUiAction.ContinuePayment))
        assertFalse(viewModel.uiState.value.payment.noBrowser)
    }

    @Test
    fun `no network on a check keeps the payment, a payment the server lost is forgotten`() = test {
        val viewModel = open()
        buy(viewModel)

        shop.api.failWith = FakeShopApi.offline
        send(viewModel, ShopUiAction.Resumed)
        assertTrue(viewModel.uiState.value.payment.checkFailed)
        assertEquals("pay-1", viewModel.uiState.value.payment.progress.pending?.paymentId)

        shop.api.failWith = FakeShopApi.http(404)
        send(viewModel, ShopUiAction.Payment(PaymentUiAction.CheckAgain))

        assertNull(viewModel.uiState.value.payment.progress.pending)
        assertNull(viewModel.uiState.value.payment.progress.result)
    }

    @Test
    fun `after the app was closed the saved payment is asked for again`() = test {
        buy(open())
        val restarted = ShopHarness(shop.api, shop.stores)
        restarted.api.status = "succeeded"

        val viewModel = open(restarted)

        assertEquals(PaymentStatus.SUCCEEDED, viewModel.uiState.value.payment.progress.result?.status)
        assertEquals(1, restarted.creditRefreshes)
    }

    @Test
    fun `another user neither sees nor asks about the payment`() = test {
        buy(open())
        val other = ShopHarness(FakeShopApi(), shop.stores, userId = "u2")

        val viewModel = open(other)
        wait(5 * POLL_INTERVAL_MILLIS)

        assertNull(viewModel.uiState.value.payment.progress.pending)
        assertTrue(other.api.asked.isEmpty())
    }

    @Test
    fun `signing out leaves the screen and stops asking`() = test {
        val viewModel = open()
        buy(viewModel)

        shop.auth.state.value = AppResult.Success(AuthState.LoggedOut)
        runCurrent()
        wait(10 * POLL_INTERVAL_MILLIS)

        assertEquals(listOf<NavRequest>(NavRequest.ResetTo(listOf(ProfileNavKey))), shop.navigator.requests)
        assertTrue(shop.api.asked.isEmpty())
        assertNull(viewModel.uiState.value.payment.progress.pending)
    }

    @Test
    fun `an answer that arrives for the previous user is dropped`() = test {
        val viewModel = open()
        buy(viewModel)
        shop.api.status = "succeeded"
        val gate = CompletableDeferred<Unit>()
        shop.api.gate = gate
        send(viewModel, ShopUiAction.Resumed)

        shop.auth.state.value = signedIn("u2")
        runCurrent()
        gate.complete(Unit)
        runCurrent()

        assertNull(viewModel.uiState.value.payment.progress.result)
        assertEquals(0, shop.creditRefreshes)
        assertEquals("pay-1", (shop.repository.getPending("u1") as com.khangtm.pokepoke.core.common.DataResult.Success).value?.paymentId)
    }
}
