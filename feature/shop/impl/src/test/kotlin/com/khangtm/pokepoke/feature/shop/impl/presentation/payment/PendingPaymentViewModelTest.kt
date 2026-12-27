package com.khangtm.pokepoke.feature.shop.impl.presentation.payment

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.testing.MainDispatcherRule
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.shop.impl.FakeShopApi
import com.khangtm.pokepoke.feature.shop.impl.ShopHarness
import com.khangtm.pokepoke.feature.shop.impl.signedIn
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
            val first = ShopHarness()
            first.start("r1", "credit_300")
            val shop = ShopHarness(FakeShopApi(), first.stores, userId = null)

            PendingPaymentViewModel(shop.auth.observeAuthState, shop.check)
            runCurrent()
            assertEquals(emptyList<String>(), shop.api.asked)

            shop.auth.state.value = signedIn("u1")
            runCurrent()
            assertEquals(listOf("pay-1"), shop.api.asked)

            shop.auth.state.value = AppResult.Success(AuthState.LoggedOut)
            runCurrent()
            shop.auth.state.value = signedIn("u2")
            runCurrent()
            assertEquals(listOf("pay-1"), shop.api.asked)
        }

    @Test
    fun `asks nothing without a payment`() = runTest(mainDispatcher.testDispatcher) {
        val shop = ShopHarness()

        PendingPaymentViewModel(shop.auth.observeAuthState, shop.check)
        runCurrent()

        assertEquals(emptyList<String>(), shop.api.asked)
    }
}
