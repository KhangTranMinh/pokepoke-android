package com.khangtm.pokepoke.e2e

import android.app.Application
import android.content.Intent
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.Lifecycle
import androidx.navigation3.runtime.NavKey
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.credit.api.CreditNavKey
import com.khangtm.pokepoke.feature.crossplatform.api.RewardsNavKey
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.feature.me.api.MeNavKey
import com.khangtm.pokepoke.feature.payment.api.SubscriptionNavKey
import com.khangtm.pokepoke.feature.payment.api.TransactionsNavKey
import com.khangtm.pokepoke.ui.translation.R
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast

/**
 * Paying and the Credit page in the whole app (docs/tasks.md T49, T60). The payment page is a browser's: here the test sees the intent that
 * opens it, and leaving and coming back are the Activity being stopped and resumed.
 */
@HiltAndroidTest
class PaymentE2eTest : E2eTest() {

    private val creditStack = listOf(MeNavKey, CreditNavKey)

    private fun start(
        path: String,
        signedIn: Boolean = true,
        topup: Boolean = true,
        subscription: Boolean = false,
        creditBalance: Boolean = true,
    ) {
        markOnboardingSeen()
        if (signedIn) seedSession()
        // Tests run without the application class, so nothing loads the flags at start: save them.
        val flags = mapOf("topup" to topup, "subscription" to subscription, "rewards" to true, "credit_balance" to creditBalance)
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
        tab(R.string.me_tab).performClick()
    }

    private fun packs() = string(R.string.payment_pack_credits, "300")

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

    private fun closeSuccessDialog() {
        compose.onNode(hasText(string(R.string.payment_done)) and hasAnyAncestor(isDialog())).performClick()
        waitFor("the dialog to close") {
            runMainLooper()
            !shows(R.string.payment_succeeded)
        }
    }

    private fun requests(path: String) = backend.calls.count { it.substringBefore('?') == "GET $path" }

    private fun savedPayment(): String? =
        runBlocking { keyValueStores.create("payment").observeAll().first()["pending_payment"] as String? }

    @Test
    fun `the Credit row opens the page, one payment is made, and the balance follows`() {
        start("home")
        openMeTab()
        waitForText(string(R.string.credit_title))
        text(string(R.string.credit_title)).performClick()
        waitForStack(MeNavKey, CreditNavKey)
        waitForText(string(R.string.payment_simulated_subtitle))
        waitForText(packs())
        waitForText("520")

        text(packs()).performClick()
        waitForPaymentPage()
        assertEquals(1, backend.paymentBodies.size)
        check(savedPayment().orEmpty().contains("pay-1"))

        // Closed without paying: nothing is told.
        leaveAndComeBack()
        waitFor("the payment to be asked for") {
            runMainLooper()
            requests("/v1/payments/orders/pay-1") == 1
        }
        compose.waitForIdle()
        assertEquals(false, shows(R.string.payment_processing))
        assertEquals(false, shows(R.string.payment_succeeded))

        // Paid after all, but the card is slow: one line, which goes away by itself.
        backend.paymentStatus = "processing"
        leaveAndComeBack()
        waitForText(string(R.string.payment_processing))
        backend.paymentStatus = "succeeded"
        backend.creditBalance = 820

        // Told in a dialog, with what was bought, once.
        waitForText(string(R.string.payment_succeeded))
        waitForText(
            string(R.string.payment_success_credits, "300") + " " + string(R.string.payment_new_balance, "820"),
        )
        closeSuccessDialog()
        waitForText("820")
        waitFor("the pending payment to be forgotten") {
            runMainLooper()
            savedPayment() == null
        }
        // The history is a page of its own: the Credit page does not load it.
        assertEquals(0, requests("/v1/me/credit/entries"))
    }

    @Test
    fun `a payment left open is asked for again after the screen is recreated`() {
        start("me/credit")
        waitForText(packs())
        text(packs()).performClick()
        waitForPaymentPage()

        backend.paymentStatus = "succeeded"
        checkNotNull(scenario).recreate()

        waitForText(string(R.string.payment_succeeded))
        assertEquals(creditStack, backStack())
        closeSuccessDialog()
        leaveAndComeBack()
        compose.waitForIdle()
        assertEquals(false, shows(R.string.payment_succeeded))
    }

    @Test
    fun `from the reward shop the top up button opens the Credit page, and Back shows the new balance there`() {
        start("rewards")
        waitForText("Charizard")

        text("Top up").performClick()

        waitForStack(ExploreNavKey, RewardsNavKey(RewardsNavKey.START_SHOP), CreditNavKey)
        waitForText(packs())
        val before = requests("/v1/rewards")
        text(packs()).performClick()
        waitForPaymentPage()
        backend.paymentStatus = "succeeded"
        backend.creditBalance = 820
        leaveAndComeBack()
        waitForText(string(R.string.payment_succeeded))
        closeSuccessDialog()

        checkNotNull(scenario).onActivity { it.onBackPressedDispatcher.onBackPressed() }

        waitForStack(ExploreNavKey, RewardsNavKey(RewardsNavKey.START_SHOP))
        waitFor("the reward shop to load again") {
            runMainLooper()
            requests("/v1/rewards") > before
        }
    }

    @Test
    fun `the deeplink me credit asks to sign in first and then shows the page`() {
        start("me/credit", signedIn = false)
        waitForStack(MeNavKey, LoginNavKey(pending = NavRequest.ResetTo(creditStack)))

        signIn()

        waitForText(packs())
        assertEquals(creditStack, backStack())
    }

    @Test
    fun `with credit_balance off the page sells credit and asks for no balance or history`() {
        start("me/credit", creditBalance = false)

        waitForText(packs())

        assertEquals(creditStack, backStack())
        assertEquals(false, shows(R.string.credit_history_title))
        assertEquals(0, requests("/v1/me/credit/entries"))
    }

    @Test
    fun `with topup off the page has the balance and the history row and nothing on sale`() {
        start("me/credit", topup = false)

        waitForText(string(R.string.credit_history_title))
        waitForText("520")

        assertEquals(false, shows(R.string.payment_top_up_title))
        assertEquals(false, shows(R.string.payment_simulated_subtitle))
        assertEquals(false, backend.calls.any { it.contains("/v1/payments") })
    }

    @Test
    fun `with both flags off the page is paused`() {
        start("me/credit", topup = false, creditBalance = false)

        waitForText("Bulbasaur")
        waitFor("the paused notice") {
            runMainLooper()
            ShadowToast.getTextOfLatestToast() == string(R.string.featureflag_paused)
        }

        assertEquals(listOf<NavKey>(HomeNavKey), backStack())
    }

    @Test
    fun `the Subscription row opens the plans, where a plan is bought and canceled, and Me then names it`() {
        start("home", subscription = true)
        openMeTab()
        waitForText(string(R.string.payment_subscription_title))
        text(string(R.string.payment_subscription_title)).performClick()
        waitForStack(MeNavKey, SubscriptionNavKey)
        waitForText(string(R.string.payment_no_plan))

        compose.onNodeWithContentDescription(
            string(R.string.payment_a11y_pair, string(R.string.payment_plan_monthly), string(R.string.payment_action_subscribe)),
        ).performScrollTo().performClick()
        waitForPaymentPage()
        check(backend.paymentBodies.single().contains("monthly"))
        backend.paymentStatus = "succeeded"
        backend.planStatus = "active"
        leaveAndComeBack()

        waitForText(string(R.string.payment_success_plan, string(R.string.payment_column_monthly)))
        closeSuccessDialog()
        waitForText(string(R.string.payment_cancel_short))
        text(string(R.string.payment_cancel_short)).performClick()
        waitForText(string(R.string.payment_cancel_title))
        compose.onNode(hasText(string(R.string.payment_cancel)) and hasAnyAncestor(isDialog())).performClick()
        waitForText(string(R.string.payment_resume))

        checkNotNull(scenario).onActivity { it.onBackPressedDispatcher.onBackPressed() }
        waitForStack(MeNavKey)
        waitForText(string(R.string.payment_plan_monthly))
    }

    @Test
    fun `the deeplink me subscription opens the plans above the Me tab`() {
        start("me/subscription", topup = false, subscription = true)

        waitForText(string(R.string.payment_no_plan))

        assertEquals(listOf(MeNavKey, SubscriptionNavKey), backStack())
    }

    @Test
    fun `the Payment history row opens the history, and Back returns to Me`() {
        start("home")
        openMeTab()
        waitForText(string(R.string.payment_transactions_title))

        text(string(R.string.payment_transactions_title)).performClick()

        waitForStack(MeNavKey, TransactionsNavKey)
        waitForText(string(R.string.payment_transaction_pack, "300"))
        text(string(R.string.payment_tab_plans)).performClick()
        waitFor("the history of the plans") {
            runMainLooper()
            backend.calls.any { it.startsWith("GET /v1/payments/transactions?type=subscription") }
        }
        assertEquals(1, backend.calls.count { it.startsWith("GET /v1/payments/transactions?type=topup") })
        checkNotNull(scenario).onActivity { it.onBackPressedDispatcher.onBackPressed() }
        waitForStack(MeNavKey)
    }

    @Test
    fun `the old store link is an unknown link`() {
        start("store")

        waitForText("Bulbasaur")

        assertEquals(listOf<NavKey>(HomeNavKey), backStack())
    }

    @Test
    fun `with both payment flags off the Me tab has no payment rows and nothing is asked`() {
        start("home", topup = false)
        openMeTab()
        waitForText(string(R.string.me_sessions_title))

        assertEquals(false, shows(R.string.payment_subscription_title))
        assertEquals(false, shows(R.string.payment_transactions_title))
        assertEquals(
            false,
            backend.calls.any { it.contains("/v1/payments") },
        )
    }

    private fun shows(label: Int): Boolean = runCatching { text(string(label)).assertExists() }.isSuccess
}
