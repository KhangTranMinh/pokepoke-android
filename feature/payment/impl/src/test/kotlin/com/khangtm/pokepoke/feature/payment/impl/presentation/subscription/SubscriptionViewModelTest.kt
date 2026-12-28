package com.khangtm.pokepoke.feature.payment.impl.presentation.subscription

import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.feature.payment.impl.FakePaymentApi
import com.khangtm.pokepoke.feature.payment.impl.FakeSubscriptionApi.Companion.plan
import com.khangtm.pokepoke.feature.payment.impl.PaymentHarness
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentStatus
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.payment.impl.domain.model.SubscriptionStatus
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.hasSections
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.isProcessingOn
import com.khangtm.pokepoke.feature.payment.impl.signedIn
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.me.api.MeNavKey
import com.khangtm.pokepoke.ui.state.toUiMessage
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SubscriptionViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val payments = PaymentHarness()
    private val server = payments.subscriptionApi

    private val viewModels = mutableListOf<SubscriptionViewModel>()

    /** The screens are closed at the end: the end of a period is waited for as long as they live. */
    private fun test(block: suspend TestScope.() -> Unit) = runTest(mainDispatcher.testDispatcher) {
        try {
            block()
        } finally {
            viewModels.forEach { it.viewModelScope.cancel() }
            viewModels.clear()
        }
    }

    private fun TestScope.open(): SubscriptionViewModel = payments.subscriptionViewModel().also {
        viewModels += it
        send(it, SubscriptionUiAction.Resumed)
    }

    private fun TestScope.send(viewModel: SubscriptionViewModel, action: SubscriptionUiAction) {
        viewModel.onAction(action)
        runCurrent()
    }

    private val SubscriptionViewModel.loaded get() = uiState.value.content as SubscriptionContent.Loaded

    private fun TestScope.buy(viewModel: SubscriptionViewModel, productId: String) =
        send(viewModel, SubscriptionUiAction.Payment(PaymentUiAction.Buy(productId)))

    @Test
    fun `each of the four states is shown`() = test {
        mapOf(
            "active" to SubscriptionStatus.ACTIVE,
            "canceled" to SubscriptionStatus.CANCELED,
            "past_due" to SubscriptionStatus.PAST_DUE,
            "expired" to SubscriptionStatus.EXPIRED,
        ).forEach { (status, expected) ->
            server.current = plan(status)
            assertEquals(expected, open().loaded.subscription?.status)
        }
    }

    @Test
    fun `a load that fails can be tried again`() = test {
        server.failWith = FakePaymentApi.offline
        val viewModel = open()
        assertEquals(SubscriptionContent.Error(AppError.NoConnection), viewModel.uiState.value.content)

        server.failWith = null
        send(viewModel, SubscriptionUiAction.Reload)

        assertNull(viewModel.loaded.subscription)
        assertEquals(listOf(PlanId.MONTHLY, PlanId.YEARLY), viewModel.loaded.plans.map { it.id })
    }

    @Test
    fun `canceling asks first, then the plan lasts to its end and can be resumed`() = test {
        server.current = plan()
        val viewModel = open()

        send(viewModel, SubscriptionUiAction.Cancel)
        assertTrue(viewModel.uiState.value.showCancelConfirm)
        send(viewModel, SubscriptionUiAction.DismissCancel)
        assertFalse("cancel" in server.calls)

        send(viewModel, SubscriptionUiAction.Cancel)
        send(viewModel, SubscriptionUiAction.ConfirmCancel)
        assertEquals(SubscriptionStatus.CANCELED, viewModel.loaded.subscription?.status)

        send(viewModel, SubscriptionUiAction.Resume)
        assertEquals(SubscriptionStatus.ACTIVE, viewModel.loaded.subscription?.status)
    }

    @Test
    fun `a change to monthly waits for the next period and can be taken back`() = test {
        server.current = plan(planId = "yearly")
        val viewModel = open()

        send(viewModel, SubscriptionUiAction.ChangePlan(PlanId.MONTHLY))
        assertEquals(PlanId.MONTHLY, viewModel.loaded.subscription?.nextPlanId)
        send(viewModel, SubscriptionUiAction.ChangePlan(PlanId.YEARLY))

        assertNull(viewModel.loaded.subscription?.nextPlanId)
    }

    @Test
    fun `no active subscription and payment required have their own texts and reload`() = test {
        server.current = plan()
        val viewModel = open()
        listOf("no_active_subscription", "payment_required").forEach { code ->
            server.failWith = FakePaymentApi.http(409, code)
            val before = server.calls.size

            send(viewModel, SubscriptionUiAction.Resume)

            assertEquals(AppError.Server(409, code).toUiMessage().text, viewModel.uiState.value.message?.text)
            assertEquals(listOf("resume", "get"), server.calls.drop(before))
            assertFalse(viewModel.uiState.value.isWorking)
        }
    }

    @Test
    fun `subscription exists - no retry, and the plan is reloaded`() = test {
        val viewModel = open()
        server.current = plan()
        payments.api.failWith = FakePaymentApi.http(409, "subscription_exists")

        buy(viewModel, "monthly")

        val failure = viewModel.uiState.value.payment.failure!!
        assertFalse(failure.canRetry)
        assertEquals(SubscriptionStatus.ACTIVE, viewModel.loaded.subscription?.status)
        send(viewModel, SubscriptionUiAction.Payment(PaymentUiAction.RetryPurchase))
        assertEquals(1, payments.api.created.size)
    }

    @Test
    fun `a plan is bought through the same payment and then shown`() = test {
        val viewModel = open()
        payments.api.productId = "monthly"

        buy(viewModel, "monthly")
        assertEquals("https://pay.example/pay-1", viewModel.uiState.value.payment.checkoutUrl)
        send(viewModel, SubscriptionUiAction.Payment(PaymentUiAction.CheckoutOpened(true)))
        payments.api.status = "succeeded"
        server.current = plan()
        send(viewModel, SubscriptionUiAction.Resumed)

        assertEquals(PaymentStatus.SUCCEEDED, viewModel.uiState.value.payment.progress.result?.status)
        assertEquals(SubscriptionStatus.ACTIVE, viewModel.loaded.subscription?.status)
    }

    @Test
    fun `a canceled plan payment shows nothing and a processing one shows here`() = test {
        val viewModel = open()
        payments.api.productId = "monthly"
        buy(viewModel, "monthly")
        send(viewModel, SubscriptionUiAction.Payment(PaymentUiAction.CheckoutOpened(true)))
        payments.api.status = "processing"
        send(viewModel, SubscriptionUiAction.Resumed)

        assertTrue(viewModel.uiState.value.payment.isProcessingOn(plans = true))
        assertFalse(viewModel.uiState.value.payment.canBuy)

        payments.api.status = "canceled"
        send(viewModel, SubscriptionUiAction.Resumed)

        assertFalse(viewModel.uiState.value.payment.hasSections(plans = true))
        assertTrue(viewModel.uiState.value.payment.canBuy)
    }

    @Test
    fun `a plan payment found finished away from the screen reloads the plan`() = test {
        payments.start("r1", "monthly")
        payments.api.productId = "monthly"
        payments.api.status = "canceled"
        val before = server.calls.size

        payments.check()

        assertEquals(before + 1, server.calls.size)
        // And whoever shows something by plan is told, once, also without a plan read before.
        assertEquals(1, payments.subscriptions.planChangeCount)
    }

    @Test
    fun `nothing is bought or changed twice while a change is on its way`() = test {
        server.current = plan("canceled")
        val viewModel = open()
        val gate = CompletableDeferred<Unit>()
        server.gate = gate

        send(viewModel, SubscriptionUiAction.Resume)
        buy(viewModel, "yearly")
        send(viewModel, SubscriptionUiAction.Resume)
        send(viewModel, SubscriptionUiAction.Cancel)

        assertTrue(payments.api.created.isEmpty())
        assertEquals(1, server.calls.count { it == "resume" })
        assertFalse(viewModel.uiState.value.showCancelConfirm)
        gate.complete(Unit)
        runCurrent()
    }

    @Test
    fun `signing out leaves the screen, and a late answer of the previous user is not shown`() = test {
        server.current = plan()
        val gate = CompletableDeferred<Unit>()
        server.gate = gate
        val viewModel = open()

        payments.auth.state.value = signedIn("u2")
        runCurrent()
        gate.complete(Unit)
        runCurrent()

        assertEquals(listOf<NavRequest>(NavRequest.ResetTo(listOf(MeNavKey))), payments.navigator.requests)
        assertEquals(SubscriptionContent.Loading, viewModel.uiState.value.content)

        payments.auth.state.value = AppResult.Success(AuthState.LoggedOut)
        runCurrent()
        assertEquals(1, payments.navigator.requests.size)
    }
}
