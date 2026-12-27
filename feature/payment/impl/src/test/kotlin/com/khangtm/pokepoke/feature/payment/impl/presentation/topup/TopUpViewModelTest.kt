package com.khangtm.pokepoke.feature.payment.impl.presentation.topup

import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.payment.impl.FakePaymentApi
import com.khangtm.pokepoke.feature.payment.impl.PaymentHarness
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentFailure
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentStatus
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.MAX_PROCESSING_POLLS
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.POLL_INTERVAL_MILLIS
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.feature.payment.impl.signedIn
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
class TopUpViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val payments = PaymentHarness()

    private val viewModels = mutableListOf<TopUpViewModel>()

    /** The screens are closed at the end: a page left open would be asked about for ever. */
    private fun test(block: suspend TestScope.() -> Unit) = runTest(mainDispatcher.testDispatcher) {
        try {
            block()
        } finally {
            viewModels.forEach { it.viewModelScope.cancel() }
            viewModels.clear()
        }
    }

    private fun TestScope.open(harness: PaymentHarness = payments): TopUpViewModel =
        harness.viewModel().also {
            viewModels += it
            it.onAction(TopUpUiAction.Resumed)
            runCurrent()
        }

    private fun TestScope.send(viewModel: TopUpViewModel, action: TopUpUiAction) {
        viewModel.onAction(action)
        runCurrent()
    }

    /** Buy, and the screen opens the page. */
    private fun TestScope.buy(viewModel: TopUpViewModel, isOpen: Boolean = true) {
        send(viewModel, TopUpUiAction.Payment(PaymentUiAction.Buy("credit_300")))
        assertEquals("https://pay.example/pay-1", viewModel.uiState.value.payment.checkoutUrl)
        send(viewModel, TopUpUiAction.Payment(PaymentUiAction.CheckoutOpened(isOpen)))
    }

    private fun TestScope.wait(millis: Long) {
        advanceTimeBy(millis)
        runCurrent()
    }

    @Test
    fun `the packs are shown, and nothing is asked without a payment`() = test {
        val viewModel = open()

        val state = viewModel.uiState.value
        assertEquals(listOf(100, 300), (state.packs as TopUpPacks.Loaded).packs.map { it.credits })
        assertTrue(state.isShown)
        assertNull(state.payment.progress.pending)
        assertTrue(payments.api.asked.isEmpty())
    }

    @Test
    fun `with the flag off nothing is shown or loaded, and it comes and goes with the flag`() = test {
        payments.topUpFlag.value = false
        val viewModel = open()
        assertFalse(viewModel.uiState.value.isShown)
        assertEquals(TopUpPacks.Loading, viewModel.uiState.value.packs)

        payments.topUpFlag.value = true
        runCurrent()
        assertTrue(viewModel.uiState.value.packs is TopUpPacks.Loaded)

        payments.topUpFlag.value = false
        runCurrent()
        assertFalse(viewModel.uiState.value.isShown)
    }

    @Test
    fun `an unfinished payment stays with the flag off`() = test {
        buy(open())
        payments.topUpFlag.value = false

        val viewModel = open()

        assertTrue(viewModel.uiState.value.isShown)
        assertEquals("pay-1", viewModel.uiState.value.payment.progress.pending?.paymentId)
    }

    @Test
    fun `packs that cannot be loaded can be asked for again`() = test {
        payments.api.failWith = FakePaymentApi.offline
        val viewModel = open()
        assertEquals(TopUpPacks.Error(AppError.NoConnection), viewModel.uiState.value.packs)

        payments.api.failWith = null
        send(viewModel, TopUpUiAction.Reload)

        assertTrue(viewModel.uiState.value.packs is TopUpPacks.Loaded)
    }

    @Test
    fun `two presses create one payment, saved before its page opens`() = test {
        val viewModel = open()

        viewModel.onAction(TopUpUiAction.Payment(PaymentUiAction.Buy("credit_300")))
        viewModel.onAction(TopUpUiAction.Payment(PaymentUiAction.Buy("credit_300")))
        viewModel.onAction(TopUpUiAction.Payment(PaymentUiAction.Buy("credit_100")))
        runCurrent()
        send(viewModel, TopUpUiAction.Payment(PaymentUiAction.Buy("credit_300")))

        assertEquals(listOf("credit_300"), payments.api.created.map { it.productId })
        assertEquals("pay-1", payments.repository.getPending("u1").let { (it as com.khangtm.pokepoke.core.common.DataResult.Success).value?.paymentId })
        assertFalse(viewModel.uiState.value.payment.canBuy)
    }

    @Test
    fun `a retry sends the same requestId, a new press a new one`() = test {
        val viewModel = open()
        payments.api.failWith = FakePaymentApi.offline
        send(viewModel, TopUpUiAction.Payment(PaymentUiAction.Buy("credit_300")))
        assertEquals(AppError.NoConnection, viewModel.uiState.value.payment.failure?.error)

        send(viewModel, TopUpUiAction.Payment(PaymentUiAction.RetryPurchase))
        payments.api.failWith = null
        send(viewModel, TopUpUiAction.Payment(PaymentUiAction.RetryPurchase))

        assertEquals(1, payments.api.created.map { it.requestId }.distinct().size)
        assertNull(viewModel.uiState.value.payment.failure)
        send(viewModel, TopUpUiAction.Payment(PaymentUiAction.CheckoutOpened(true)))
        send(viewModel, TopUpUiAction.Resumed)
        send(viewModel, TopUpUiAction.Payment(PaymentUiAction.Buy("credit_300")))
        assertNotEquals(payments.api.created.first().requestId, payments.api.created.last().requestId)
    }

    @Test
    fun `while the page is open the server is asked until the payment succeeds`() = test {
        val viewModel = open()
        buy(viewModel)

        wait(2 * POLL_INTERVAL_MILLIS)
        assertEquals(2, payments.api.asked.size)
        payments.api.status = "succeeded"
        wait(POLL_INTERVAL_MILLIS)
        wait(10 * POLL_INTERVAL_MILLIS)

        val progress = viewModel.uiState.value.payment.progress
        assertEquals(PaymentStatus.SUCCEEDED, progress.result?.status)
        assertEquals(420, progress.result?.creditBalance)
        assertNull(progress.pending)
        assertEquals(1, payments.creditRefreshes)
        assertEquals(3, payments.api.asked.size)

        send(viewModel, TopUpUiAction.Payment(PaymentUiAction.DismissResult))
        assertNull(viewModel.uiState.value.payment.progress.result)
    }

    @Test
    fun `a closed page means nothing - the server is asked once and the payment is not finished`() = test {
        val viewModel = open()
        buy(viewModel)
        payments.api.failureCode = "card_declined"

        send(viewModel, TopUpUiAction.Resumed)
        wait(10 * POLL_INTERVAL_MILLIS)

        val state = viewModel.uiState.value
        assertEquals(1, payments.api.asked.size)
        assertEquals(PaymentStatus.PENDING, state.payment.progress.latest?.status)
        assertEquals(PaymentFailure.CARD_DECLINED, state.payment.progress.latest?.failure)
        assertEquals("pay-1", state.payment.progress.pending?.paymentId)
        assertTrue(state.payment.canBuy)

        send(viewModel, TopUpUiAction.Payment(PaymentUiAction.ContinuePayment))
        assertEquals("https://pay.example/pay-1", viewModel.uiState.value.payment.checkoutUrl)
    }

    @Test
    fun `canceled and expired end the payment without touching the balance`() {
        listOf("canceled" to PaymentStatus.CANCELED, "expired" to PaymentStatus.EXPIRED).forEach { (status, expected) ->
            val harness = PaymentHarness()
            test {
                val viewModel = open(harness)
                buy(viewModel)
                harness.api.status = status

                send(viewModel, TopUpUiAction.Resumed)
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
        payments.api.status = "processing"

        send(viewModel, TopUpUiAction.Resumed)
        wait(MAX_PROCESSING_POLLS * POLL_INTERVAL_MILLIS)
        val after60Seconds = payments.api.asked.size
        wait(10 * POLL_INTERVAL_MILLIS)

        assertEquals(1 + MAX_PROCESSING_POLLS, after60Seconds)
        assertEquals(after60Seconds, payments.api.asked.size)
        assertFalse(viewModel.uiState.value.payment.canBuy)

        payments.api.status = "succeeded"
        send(viewModel, TopUpUiAction.Payment(PaymentUiAction.CheckAgain))
        assertEquals(PaymentStatus.SUCCEEDED, viewModel.uiState.value.payment.progress.result?.status)
    }

    @Test
    fun `processing also stops after 60 seconds with the page still open`() = test {
        val viewModel = open()
        buy(viewModel)
        payments.api.status = "processing"

        wait(40 * POLL_INTERVAL_MILLIS)

        // The first answer, then MAX_PROCESSING_POLLS more.
        assertEquals(1 + MAX_PROCESSING_POLLS, payments.api.asked.size)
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
        assertTrue(payments.api.asked.isEmpty())
        send(viewModel, TopUpUiAction.Payment(PaymentUiAction.ContinuePayment))
        assertFalse(viewModel.uiState.value.payment.noBrowser)
    }

    @Test
    fun `no network on a check keeps the payment, a payment the server lost is forgotten`() = test {
        val viewModel = open()
        buy(viewModel)

        payments.api.failWith = FakePaymentApi.offline
        send(viewModel, TopUpUiAction.Resumed)
        assertTrue(viewModel.uiState.value.payment.checkFailed)
        assertEquals("pay-1", viewModel.uiState.value.payment.progress.pending?.paymentId)

        payments.api.failWith = FakePaymentApi.http(404)
        send(viewModel, TopUpUiAction.Payment(PaymentUiAction.CheckAgain))

        assertNull(viewModel.uiState.value.payment.progress.pending)
        assertNull(viewModel.uiState.value.payment.progress.result)
    }

    @Test
    fun `after the app was closed the saved payment is asked for again`() = test {
        buy(open())
        val restarted = PaymentHarness(payments.api, payments.stores)
        restarted.api.status = "succeeded"

        val viewModel = open(restarted)

        assertEquals(PaymentStatus.SUCCEEDED, viewModel.uiState.value.payment.progress.result?.status)
        assertEquals(1, restarted.creditRefreshes)
    }

    @Test
    fun `another user neither sees nor asks about the payment`() = test {
        buy(open())
        val other = PaymentHarness(FakePaymentApi(), payments.stores, userId = "u2")

        val viewModel = open(other)
        wait(5 * POLL_INTERVAL_MILLIS)

        assertNull(viewModel.uiState.value.payment.progress.pending)
        assertTrue(other.api.asked.isEmpty())
    }

    @Test
    fun `signing out stops asking`() = test {
        val viewModel = open()
        buy(viewModel)

        payments.auth.state.value = AppResult.Success(AuthState.LoggedOut)
        runCurrent()
        wait(10 * POLL_INTERVAL_MILLIS)

        assertTrue(payments.api.asked.isEmpty())
        assertNull(viewModel.uiState.value.payment.progress.pending)
    }

    @Test
    fun `an answer that arrives for the previous user is dropped`() = test {
        val viewModel = open()
        buy(viewModel)
        payments.api.status = "succeeded"
        val gate = CompletableDeferred<Unit>()
        payments.api.gate = gate
        send(viewModel, TopUpUiAction.Resumed)

        payments.auth.state.value = signedIn("u2")
        runCurrent()
        gate.complete(Unit)
        runCurrent()

        assertNull(viewModel.uiState.value.payment.progress.result)
        assertEquals(0, payments.creditRefreshes)
        assertEquals("pay-1", (payments.repository.getPending("u1") as com.khangtm.pokepoke.core.common.DataResult.Success).value?.paymentId)
    }
}
