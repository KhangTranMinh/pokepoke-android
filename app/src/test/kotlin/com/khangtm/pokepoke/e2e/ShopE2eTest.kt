package com.khangtm.pokepoke.e2e

import android.app.Application
import android.content.Intent
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.lifecycle.Lifecycle
import androidx.navigation3.runtime.NavKey
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.crossplatform.api.RewardsNavKey
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.shop.api.ShopNavKey
import com.khangtm.pokepoke.feature.shop.api.SubscriptionNavKey
import com.khangtm.pokepoke.feature.shop.api.TransactionsNavKey
import com.khangtm.pokepoke.ui.translation.R
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.Shadows.shadowOf

/**
 * The Shop in the whole app (docs/tasks.md T49). The payment page is a browser's: here the test sees the intent that
 * opens it, and leaving and coming back are the Activity being stopped and resumed.
 */
@HiltAndroidTest
class ShopE2eTest : E2eTest() {

    private val shopStack = listOf(ProfileNavKey, ShopNavKey)

    private fun start(path: String, signedIn: Boolean = true, topup: Boolean = true, subscription: Boolean = false) {
        markOnboardingSeen()
        if (signedIn) seedSession()
        // Tests run without the application class, so nothing loads the flags at start: save them.
        val flags = mapOf("topup" to topup, "subscription" to subscription, "rewards" to true, "credit_balance" to true)
        runBlocking {
            flags.forEach { (flag, enabled) -> keyValueStores.create("feature_flags").putBoolean(flag, enabled) }
        }
        backend.features = flags
        backend.creditBalance = 520
        launch(deepLink(path))
    }

    private fun waitForStack(vararg keys: NavKey) = waitFor("the back stack ${keys.toList()}") {
        runMainLooper()
        backStack() == keys.toList()
    }

    private fun openMeTab() {
        waitForText("Bulbasaur")
        tab(R.string.profile_tab).performClick()
    }

    private fun packs() = string(R.string.shop_pack_credits, "300")

    private fun tapInList(label: String) {
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(label))
        text(label).performClick()
    }

    /** The next Activity the app asked for that is a web page. */
    private fun waitForPaymentPage() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        var page: Intent? = null
        waitFor("the payment page") {
            runMainLooper()
            page = shadowOf(application).nextStartedActivity?.takeIf { it.action == Intent.ACTION_VIEW } ?: page
            page != null
        }
        assertEquals("https://pay.example/1", page?.dataString)
    }

    /** The browser covers the app, then the user closes it. */
    private fun leaveAndComeBack() {
        checkNotNull(scenario).moveToState(Lifecycle.State.STARTED)
        checkNotNull(scenario).moveToState(Lifecycle.State.RESUMED)
    }

    private fun savedPayment(): String? =
        runBlocking { keyValueStores.create("shop").observeAll().first()["pending_payment"] as String? }

    @Test
    fun `the Me tab opens the Shop, one payment is made, and closing the page asks the server`() {
        start("home")
        openMeTab()
        waitForText(string(R.string.shop_title))
        text(string(R.string.shop_title)).performClick()
        waitForStack(ProfileNavKey, ShopNavKey)
        waitForText(string(R.string.shop_simulated_subtitle))
        waitForText(packs())

        text(packs()).performClick()
        waitForPaymentPage()
        assertEquals(1, backend.paymentBodies.size)
        check(savedPayment().orEmpty().contains("pay-1"))

        leaveAndComeBack()

        waitForText(string(R.string.shop_unfinished))

        // While the check of coming back runs, the button is a spinner with no text.
        waitForText(string(R.string.shop_check_again))
        backend.paymentStatus = "succeeded"
        backend.creditBalance = 820
        tapInList(string(R.string.shop_check_again))

        waitForText(string(R.string.shop_succeeded))
        waitFor("the pending payment to be forgotten") {
            runMainLooper()
            savedPayment() == null
        }
        waitFor("the new balance to be saved") {
            runMainLooper()
            runBlocking { keyValueStores.create("credit").observeString("balance").first() } == "820|0190d0f2-aaaa"
        }
    }

    @Test
    fun `from the reward shop the top up button opens the Shop, and Back shows the new balance there`() {
        start("rewards")
        waitForText("Charizard")

        text("Top up").performClick()

        waitForStack(ExploreNavKey, RewardsNavKey(RewardsNavKey.START_SHOP), ShopNavKey)
        waitForText(packs())
        val before = backend.calls.count { it == "GET /v1/rewards" }
        text(packs()).performClick()
        waitForPaymentPage()
        backend.paymentStatus = "succeeded"
        backend.creditBalance = 820
        leaveAndComeBack()
        waitForText(string(R.string.shop_succeeded))

        checkNotNull(scenario).onActivity { it.onBackPressedDispatcher.onBackPressed() }

        waitForStack(ExploreNavKey, RewardsNavKey(RewardsNavKey.START_SHOP))
        waitFor("the reward shop to load again") {
            runMainLooper()
            backend.calls.count { it == "GET /v1/rewards" } > before
        }
    }

    @Test
    fun `the deeplink store asks to sign in first and then shows the Shop`() {
        start("store", signedIn = false)
        waitForStack(ProfileNavKey, LoginNavKey(pending = NavRequest.ResetTo(shopStack)))

        signIn()

        waitForText(packs())
        assertEquals(shopStack, backStack())
    }

    @Test
    fun `with both flags the Me tab leads through the Shop to the plans, where a plan is bought and canceled`() {
        start("home", subscription = true)
        openMeTab()
        waitForText(string(R.string.profile_shop_all))
        text(string(R.string.profile_shop_all)).performClick()
        waitForStack(ProfileNavKey, ShopNavKey)
        waitForText(string(R.string.shop_subscription_title))
        text(string(R.string.shop_subscription_title)).performClick()
        waitForStack(ProfileNavKey, ShopNavKey, SubscriptionNavKey)
        waitForText(string(R.string.shop_no_plan))

        tapInList(string(R.string.shop_plan_monthly))
        waitForPaymentPage()
        check(backend.paymentBodies.single().contains("monthly"))
        backend.paymentStatus = "succeeded"
        backend.planStatus = "active"
        leaveAndComeBack()

        waitForText(string(R.string.shop_status_active))
        tapInList(string(R.string.shop_cancel))
        waitForText(string(R.string.shop_cancel_title))
        compose.onNode(hasText(string(R.string.shop_cancel)) and hasAnyAncestor(isDialog())).performClick()
        waitForText(string(R.string.shop_status_canceled))
    }

    @Test
    fun `the deeplink store slash subscription opens the plans above the Me tab`() {
        start("store/subscription", topup = false, subscription = true)

        waitForText(string(R.string.shop_no_plan))

        assertEquals(listOf(ProfileNavKey, SubscriptionNavKey), backStack())
    }

    @Test
    fun `the Shop opens the transaction history, and Back returns to the Shop`() {
        start("store")
        waitForText(packs())

        tapInList(string(R.string.shop_transactions_title))

        waitForStack(ProfileNavKey, ShopNavKey, TransactionsNavKey)
        waitForText(string(R.string.shop_transaction_topup))
        checkNotNull(scenario).onActivity { it.onBackPressedDispatcher.onBackPressed() }
        waitForStack(ProfileNavKey, ShopNavKey)
    }

    @Test
    fun `with the flag off the Me tab has no row and the app asks nothing about payments`() {
        start("home", topup = false)
        openMeTab()
        waitForText(string(R.string.profile_sessions_title))

        assertEquals(false, runCatching { text(string(R.string.shop_title)).assertExists() }.isSuccess)
        assertEquals(
            false,
            backend.calls.any { it.contains("/v1/store") || it.contains("/v1/payments") || it.contains("subscription") },
        )
    }
}
