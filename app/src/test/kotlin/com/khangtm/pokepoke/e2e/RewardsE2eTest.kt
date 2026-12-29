package com.khangtm.pokepoke.e2e

import android.os.Looper
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.navigation3.runtime.NavKey
import androidx.test.platform.app.InstrumentationRegistry
import com.khangtm.pokepoke.BuildConfig
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.analytics.api.AnalyticsStarter
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.crossplatform.api.RewardsNavKey
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.ui.translation.R
import dagger.hilt.android.testing.HiltAndroidTest
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast

/**
 * The reward shop in the whole app (docs/tasks.md T46): the real library, the real `HostApi` over the app's OkHttp.
 * The texts of the page are the library's own.
 */
@HiltAndroidTest
class RewardsE2eTest : E2eTest() {

    @Inject lateinit var starter: AnalyticsStarter

    private val shopStack = listOf(ExploreNavKey, RewardsNavKey(RewardsNavKey.START_SHOP))
    private val cartStack = listOf(ExploreNavKey, RewardsNavKey(RewardsNavKey.START_CART))

    private fun start(path: String, signedIn: Boolean = true, rewards: Boolean = true, tracking: Boolean = false) {
        markOnboardingSeen()
        if (signedIn) seedSession()
        // Tests run without the application class, so nothing loads the flags at start: save them.
        val flags = mapOf("rewards" to rewards, "credit_balance" to true, "quiz" to true, "event_tracking" to tracking)
        runBlocking {
            flags.forEach { (flag, enabled) -> keyValueStores.create("feature_flags").putBoolean(flag, enabled) }
        }
        backend.features = flags
        backend.creditBalance = 520
        launch(deepLink(path))
    }

    /** Also after a system back, which shows nothing to wait for: [runMainLooper] runs the frames too. */
    private fun waitForStack(vararg keys: NavKey) = waitFor("the back stack ${keys.toList()}") {
        runMainLooper()
        backStack() == keys.toList()
    }

    private fun systemBack() {
        checkNotNull(scenario).onActivity { it.onBackPressedDispatcher.onBackPressed() }
    }

    private fun savedBalance(): String? =
        runBlocking { keyValueStores.create("credit").observeString("balance").first() }

    private fun waitForSavedBalance(balance: Int) = waitFor("the saved balance $balance, is ${savedBalance()}") {
        shadowOf(Looper.getMainLooper()).idle()
        savedBalance() == "$balance|0190d0f2-aaaa"
    }

    private fun balanceLoads() = backend.calls.count { it == "GET /v1/me/credit" }

    @Test
    fun `the card opens the shop once on a double tap, and Back returns to Explore`() {
        start("explore")
        val open = string(R.string.rewards_card_title)
        waitForText(open)
        val click = checkNotNull(text(open).fetchSemanticsNode().config[SemanticsActions.OnClick].action)

        checkNotNull(scenario).onActivity {
            click()
            click()
        }

        waitForText("Charizard")
        compose.waitForIdle()
        assertEquals(shopStack, backStack())

        systemBack()

        waitForStack(ExploreNavKey)
    }

    @Test
    fun `the deeplink rewards opens the shop, and Back from the cart stays in the page first`() {
        start("rewards")
        waitForText("Charizard")
        assertEquals(shopStack, backStack())
        assertEquals(false, "GET /v1/me/cart" in backend.calls)

        description(OPEN_CART).performClick()
        waitForText(CART_NOTE)

        systemBack()

        waitForText("Plan discount 5%")
        waitFor("the cart to be left") { compose.onAllNodesWithText(CART_NOTE).fetchSemanticsNodes().isEmpty() }
        assertEquals(shopStack, backStack())

        systemBack()

        waitForStack(ExploreNavKey)
    }

    @Test
    fun `the deeplink rewards cart opens the cart, whose back goes to the shop`() {
        start("rewards/cart")
        waitForText(CART_NOTE)
        assertEquals(cartStack, backStack())
        assertEquals(false, "GET /v1/rewards" in backend.calls)

        systemBack()

        waitForText("Charizard")
        waitFor("the shop to be loaded") {
            runMainLooper()
            "GET /v1/rewards" in backend.calls
        }
        assertEquals(cartStack, backStack())
    }

    @Test
    fun `redeeming spends credit, and Me shows the new balance`() {
        start("rewards/cart")
        waitForText(CART_NOTE)
        waitForSavedBalance(520)

        // The buttons of the two steps are in the bar pinned under the list.
        text("Redeem").performClick()
        waitForText("Confirm order")
        text("Redeem for 475 credits").performClick()
        waitForText("You got your cards")

        waitForSavedBalance(45)
        val order = backend.checkoutBodies.single()
        check(Regex("""\{"checkoutId":"[0-9a-f-]{36}","items":\[\{"rewardId":7,"finalPrice":475\}\]\}""").matches(order)) {
            order
        }

        // Closed by system back, which the page does not report: the app loads the balance once more.
        val loads = balanceLoads()
        systemBack() // the result, back to the cart
        waitForText(CART_NOTE)
        systemBack() // the cart, back to the shop
        waitForText("Charizard")
        systemBack()
        waitForStack(ExploreNavKey)
        waitFor("the balance to be loaded after closing") {
            runMainLooper()
            balanceLoads() > loads
        }

        tab(R.string.me_tab).performClick()
        waitForText("45")
    }

    @Test
    fun `signed out, the deeplink asks to sign in first and then shows the cart`() {
        start("rewards/cart", signedIn = false)
        val pending = LoginNavKey(pending = NavRequest.ResetTo(cartStack))
        waitForStack(ExploreNavKey, pending)

        signIn()

        waitForText(CART_NOTE)
        assertEquals(cartStack, backStack())
    }

    @Test
    fun `with the flag off there is no card and the deeplink ends on Home`() {
        start("rewards", rewards = false)

        waitForText("Bulbasaur")
        waitFor("the paused notice") {
            shadowOf(Looper.getMainLooper()).idle()
            ShadowToast.getTextOfLatestToast() == string(R.string.featureflag_paused)
        }
        assertEquals(listOf<NavKey>(HomeNavKey), backStack())

        tab(R.string.explore_tab).performClick()
        waitForText(string(R.string.quiz_card_title))
        assertEquals(0, compose.onAllNodesWithText(string(R.string.rewards_card_title)).fetchSemanticsNodes().size)
        assertEquals(false, "GET /v1/rewards" in backend.calls)
    }

    @Test
    fun `a session that ends while the page is open closes it, and signing in comes back to it`() {
        start("rewards")
        waitForText("Charizard")
        backend.cartUnauthorizedOnce = "unauthorized"

        description(OPEN_CART).performClick()

        waitForStack(ExploreNavKey, LoginNavKey(pending = NavRequest.Push(RewardsNavKey())))
        signIn()
        waitForText("Charizard")
        assertEquals(shopStack, backStack())
    }

    /** The badge for testers, as the flavor says (T73): hidden from screen readers, so only its test tag shows. */
    @Test
    fun `the page draws its badge in every flavor but prod`() {
        start("rewards")
        waitForText("Charizard")

        val badges = compose.onAllNodesWithTag("CMP 0.6.0", useUnmergedTree = true).fetchSemanticsNodes()

        assertEquals(if (BuildConfig.PAGE_BADGE_ENABLED) 1 else 0, badges.size)
    }

    @Test
    fun `while the topup flag is off the top up button says it cannot`() {
        start("rewards")
        waitForText("Charizard")

        text("Top up").performClick()

        waitForText(string(R.string.rewards_topup_unavailable))
        assertEquals(shopStack, backStack())
    }

    @Test
    fun `each screen of the page is recorded once, under the name the page gives`() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync { starter.start() }
        start("rewards", tracking = true)
        waitForText("Charizard")
        waitForQueue("app_opened {}", screen("rewards"))

        checkNotNull(scenario).recreate()
        waitForText("Charizard")
        description(OPEN_CART).performClick()
        waitForText(CART_NOTE)

        waitForQueue("app_opened {}", screen("rewards"), screen("cart"))

        systemBack()

        waitForQueue("app_opened {}", screen("rewards"), screen("cart"), screen("rewards"))
    }

    private companion object {
        const val OPEN_CART = "Open cart, 1 items"
        /** The notes under the cart are one text: the discount of the plan, then that nothing is reserved. */
        const val CART_NOTE =
            "Plan discount 5%\nNothing is reserved. Items in your cart can still be redeemed by someone else."
    }
}
