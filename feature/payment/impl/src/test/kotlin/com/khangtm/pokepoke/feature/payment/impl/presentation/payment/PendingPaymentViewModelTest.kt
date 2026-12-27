package com.khangtm.pokepoke.feature.payment.impl.presentation.payment

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.payment.impl.FakePaymentApi
import com.khangtm.pokepoke.feature.payment.impl.PaymentHarness
import com.khangtm.pokepoke.feature.payment.impl.signedIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PendingPaymentViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    @Test
    fun `asks about a saved payment when the app opens and when its user signs in again`() =
        runTest(mainDispatcher.testDispatcher) {
            val first = PaymentHarness()
            first.start("r1", "credit_300")
            val payments = PaymentHarness(FakePaymentApi(), first.stores, userId = null)

            PendingPaymentViewModel(payments.auth.observeAuthState, payments.check)
            runCurrent()
            assertEquals(emptyList<String>(), payments.api.asked)

            payments.auth.state.value = signedIn("u1")
            runCurrent()
            assertEquals(listOf("pay-1"), payments.api.asked)

            payments.auth.state.value = AppResult.Success(AuthState.LoggedOut)
            runCurrent()
            payments.auth.state.value = signedIn("u2")
            runCurrent()
            assertEquals(listOf("pay-1"), payments.api.asked)
        }

    @Test
    fun `asks nothing without a payment`() = runTest(mainDispatcher.testDispatcher) {
        val payments = PaymentHarness()

        PendingPaymentViewModel(payments.auth.observeAuthState, payments.check)
        runCurrent()

        assertEquals(emptyList<String>(), payments.api.asked)
    }
}
