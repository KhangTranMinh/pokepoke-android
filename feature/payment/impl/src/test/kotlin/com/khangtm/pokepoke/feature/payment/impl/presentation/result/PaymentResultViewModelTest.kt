package com.khangtm.pokepoke.feature.payment.impl.presentation.result

import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.me.api.MeNavKey
import com.khangtm.pokepoke.feature.onboarding.api.OnboardingNavKey
import com.khangtm.pokepoke.feature.payment.impl.FakePaymentApi
import com.khangtm.pokepoke.feature.payment.impl.PaymentHarness
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentSuccess
import com.khangtm.pokepoke.feature.payment.impl.signedIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentResultViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val payments = PaymentHarness()

    private val viewModels = mutableListOf<PaymentResultViewModel>()

    private fun test(block: suspend TestScope.() -> Unit) = runTest(mainDispatcher.testDispatcher) {
        try {
            block()
        } finally {
            viewModels.forEach { it.viewModelScope.cancel() }
        }
    }

    private fun TestScope.open(harness: PaymentHarness = payments, isFocused: Boolean = true): PaymentResultViewModel =
        harness.resultViewModel().also {
            viewModels += it
            it.onAction(PaymentResultUiAction.WindowFocus(isFocused))
            runCurrent()
        }

    /** A press on "buy" and a check that finds it paid. */
    private suspend fun TestScope.pay(productId: String = "credit_300", credits: Int? = 300, harness: PaymentHarness = payments) {
        harness.api.status = "pending"
        harness.api.productId = productId
        harness.start("r${harness.api.created.size}", productId, credits)
        harness.api.status = "succeeded"
        harness.check()
        runCurrent()
    }

    private val PaymentResultViewModel.success: PaymentSuccess? get() = uiState.value.success

    private fun TestScope.dismiss(viewModel: PaymentResultViewModel) {
        viewModel.onAction(PaymentResultUiAction.Dismiss)
        runCurrent()
    }

    @Test
    fun `a success is told on any screen, with what was bought, until OK`() = test {
        val viewModel = open()

        pay()

        assertEquals(PaymentSuccess("pay-1", "credit_300", 300, 420), viewModel.success)
        dismiss(viewModel)
        assertNull(viewModel.success)
        payments.check()
        assertNull(open().success)
    }

    @Test
    fun `the open dialog keeps the success although it takes the focus`() = test {
        val viewModel = open()
        pay()

        viewModel.onAction(PaymentResultUiAction.WindowFocus(false))
        viewModel.onAction(PaymentResultUiAction.WindowFocus(true))

        assertEquals("pay-1", viewModel.success?.paymentId)
    }

    @Test
    fun `it waits while something else has the focus`() = test {
        val viewModel = open(isFocused = false)
        pay()
        assertNull(viewModel.success)

        viewModel.onAction(PaymentResultUiAction.WindowFocus(true))

        assertEquals("pay-1", viewModel.success?.paymentId)
    }

    @Test
    fun `it waits for onboarding to be left`() = test {
        payments.navigator.execute(NavRequest.ResetTo(listOf(OnboardingNavKey(NavRequest.ResetTo(listOf(MeNavKey))))))
        val viewModel = open()
        pay()
        assertNull(viewModel.success)

        payments.navigator.execute(NavRequest.ResetTo(listOf(MeNavKey)))
        Snapshot.sendApplyNotifications()
        runCurrent()

        assertEquals("pay-1", viewModel.success?.paymentId)
    }

    @Test
    fun `a payment paid while the app was closed is told when it is opened`() = test {
        payments.start("r1", "credit_300", 300)
        val restarted = PaymentHarness(payments.api, payments.stores)
        restarted.api.status = "succeeded"

        val viewModel = open(restarted)

        assertEquals(PaymentSuccess("pay-1", "credit_300", 300, 420), viewModel.success)
    }

    @Test
    fun `a success not dismissed yet is told again after the app was closed, a dismissed one is not`() = test {
        pay()
        val restarted = PaymentHarness(payments.api, payments.stores)

        val viewModel = open(restarted)
        assertEquals("pay-1", viewModel.success?.paymentId)
        dismiss(viewModel)

        assertNull(open(PaymentHarness(payments.api, payments.stores)).success)
    }

    @Test
    fun `two successes are told one after the other, each once`() = test {
        val viewModel = open(isFocused = false)
        pay()
        pay(credits = 100)
        viewModel.onAction(PaymentResultUiAction.WindowFocus(true))
        assertEquals("pay-1", viewModel.success?.paymentId)

        dismiss(viewModel)
        // The next one opens when the focus is back from the first dialog.
        viewModel.onAction(PaymentResultUiAction.WindowFocus(false))
        viewModel.onAction(PaymentResultUiAction.WindowFocus(true))

        assertEquals("pay-2", viewModel.success?.paymentId)
        dismiss(viewModel)
        assertNull(viewModel.success)
    }

    @Test
    fun `signing out removes it for good`() = test {
        val viewModel = open()
        pay()

        payments.repository.clear()
        payments.auth.state.value = AppResult.Success(AuthState.LoggedOut)
        runCurrent()
        assertNull(viewModel.success)

        payments.auth.state.value = signedIn("u1")
        runCurrent()
        assertNull(viewModel.success)
    }

    @Test
    fun `another user is not told`() = test {
        pay()

        assertNull(open(PaymentHarness(FakePaymentApi(), payments.stores, userId = "u2")).success)
    }

    @Test
    fun `the number of credits is only that of the pack pressed`() = test {
        val viewModel = open()
        // The server answers the press with the payment being processed, of another product.
        payments.api.status = "processing"
        payments.api.answeredProductId = "credit_100"
        payments.start("r1", "credit_300", 300)
        payments.api.productId = "credit_100"
        payments.api.status = "succeeded"
        payments.check()
        runCurrent()

        assertEquals(PaymentSuccess("pay-1", "credit_100", null, 420), viewModel.success)
    }

    @Test
    fun `pending, canceled and expired payments are not told`() = test {
        val viewModel = open()
        listOf("pending", "canceled", "expired").forEach { status ->
            payments.api.status = "pending"
            payments.start("r-$status", "credit_300", 300)
            payments.api.status = status
            payments.check()
            runCurrent()

            assertNull(viewModel.success)
        }
    }

    @Test
    fun `asks about a saved payment when the app opens and when its user signs in again`() = test {
        payments.start("r1", "credit_300")
        val restarted = PaymentHarness(FakePaymentApi(), payments.stores, userId = null)

        open(restarted)
        assertEquals(emptyList<String>(), restarted.api.asked)

        restarted.auth.state.value = signedIn("u1")
        runCurrent()
        assertEquals(listOf("pay-1"), restarted.api.asked)

        restarted.auth.state.value = AppResult.Success(AuthState.LoggedOut)
        runCurrent()
        restarted.auth.state.value = signedIn("u2")
        runCurrent()
        assertEquals(listOf("pay-1"), restarted.api.asked)
    }

    @Test
    fun `asks nothing without a payment`() = test {
        open()

        assertEquals(emptyList<String>(), payments.api.asked)
    }
}
