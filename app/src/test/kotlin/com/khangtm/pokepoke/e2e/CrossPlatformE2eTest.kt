package com.khangtm.pokepoke.e2e

import android.os.Looper
import androidx.compose.ui.test.performClick
import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.crossplatform.api.RewardsNavKey
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.ui.translation.R
import dagger.hilt.android.testing.HiltAndroidTest
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.SocketEffect
import okhttp3.Call
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast

/**
 * The Compose Multiplatform page in the whole app (docs/tasks.md T39), through the reward shop: the real library, the
 * real `HostApi` over the app's OkHttp. The texts of the page are the library's own.
 */
@HiltAndroidTest
class CrossPlatformE2eTest : E2eTest() {

    @Inject lateinit var client: OkHttpClient

    private val pageKey = RewardsNavKey(RewardsNavKey.START_SHOP)

    private val pageStack = listOf(ExploreNavKey, pageKey)

    private val loginStack
        get() = listOf(ExploreNavKey, LoginNavKey(pending = NavRequest.ResetTo(pageStack)))

    private fun openPage() {
        markOnboardingSeen()
        seedSession()
        // Saved like after an earlier start (tests run without the application class). Without it the gate waits at
        // most 3 s for the server, on a clock the test runs ahead of the real network.
        runBlocking { keyValueStores.create("feature_flags").putBoolean(FLAG, true) }
        backend.features = mapOf(FLAG to true)
        launch(deepLink("rewards"))
        // The load of the flags that the gate started must be over, or a later one would be counted with it.
        waitFor("the flags to be loaded") {
            runMainLooper()
            backend.calls.count { it == "GET /v1/features" } == 1
        }
        assertEquals(pageStack, backStack())
    }

    private fun openShop() {
        openPage()
        waitForText("Charizard")
    }

    private fun openCart() = description(OPEN_CART).performClick()

    private fun runningPaymentCalls() = client.dispatcher.runningCalls()
        .filter { it.request().url.encodedPath == "/v1/rewards" }

    /** The login and the logout continue on the main looper, which nothing else runs while the test waits. */
    private fun waitForStack(expected: List<NavKey>) = waitFor("the back stack $expected") {
        shadowOf(Looper.getMainLooper()).idle()
        backStack() == expected
    }

    private fun openSlowPage(): Call {
        backend.shopAnswer = MockResponse.Builder().headersDelay(30, TimeUnit.SECONDS).body("{}").build()
        openPage()
        waitFor("the request of the page") { runningPaymentCalls().size == 1 }
        return runningPaymentCalls().single()
    }

    /** The page is disposed by frames: idling the looper does not move its clock, [runMainLooper] does. */
    private fun waitForCancellation(call: Call) = waitFor("the call to be cancelled") {
        runMainLooper()
        call.isCanceled()
    }

    @Test
    fun `the deeplink opens the page, which calls the backend through the app`() {
        openShop()

        assertTrue(backend.calls.contains("GET /v1/rewards"))
    }

    @Test
    fun `an expired access token is refreshed and the page gets a normal answer`() {
        openShop()
        backend.cartUnauthorizedOnce = "token_expired"

        openCart()

        waitForText(CART_NOTE)
        assertEquals(1, backend.calls.count { it == "POST /v1/auth/refresh" })
        assertEquals(pageStack, backStack())
    }

    @Test
    fun `an ended session closes the page, opens Login and comes back after signing in`() {
        openShop()
        backend.cartUnauthorizedOnce = "unauthorized"

        openCart()

        val pending = LoginNavKey(pending = NavRequest.Push(pageKey))
        waitForStack(listOf(ExploreNavKey, pending))

        signIn()

        waitForText("Charizard")
        assertEquals(pageStack, backStack())
    }

    @Test
    fun `server errors reach the page as they are`() {
        openShop()
        backend.cartAnswer = MockResponse.Builder().code(500).body("{}").build()

        openCart()

        waitForText("Couldn't load rewards")
        waitForText("Please try again in a moment.")
        assertEquals(pageStack, backStack())
    }

    @Test
    fun `without network the page says so`() {
        openShop()
        backend.cartAnswer = MockResponse.Builder().onResponseStart(SocketEffect.CloseSocket()).build()

        openCart()

        waitForText("You're offline")
        waitForText("Check your connection and try again.")
    }

    @Test
    fun `system back leaves the page and cancels its request`() {
        val call = openSlowPage()

        scenario?.onActivity { it.onBackPressedDispatcher.onBackPressed() }

        waitForCancellation(call)
        assertEquals(listOf<NavKey>(ExploreNavKey), backStack())
    }

    @Test
    fun `the close button of the page goes back and cancels its request`() {
        val call = openSlowPage()

        description("Close").performClick()

        waitForCancellation(call)
        assertEquals(listOf<NavKey>(ExploreNavKey), backStack())
    }

    @Test
    fun `signed out, the deeplink asks to sign in first`() {
        markOnboardingSeen()
        backend.features = mapOf(FLAG to true)

        runBlocking { keyValueStores.create("feature_flags").putBoolean(FLAG, true) }

        launch(deepLink("rewards"))
        waitForStack(loginStack)
        signIn()

        waitForText("Charizard")
        assertEquals(pageStack, backStack())
    }

    @Test
    fun `with the flag off the deeplink ends on Home with a notice`() {
        markOnboardingSeen()
        seedSession()
        backend.features = mapOf(FLAG to false)

        launch(deepLink("rewards"))

        waitForText("Bulbasaur")
        waitFor("the paused notice") {
            shadowOf(Looper.getMainLooper()).idle()
            ShadowToast.getTextOfLatestToast() == string(R.string.featureflag_paused)
        }
        assertEquals(listOf<NavKey>(HomeNavKey), backStack())
    }

    private companion object {
        const val FLAG = "rewards"
        const val OPEN_CART = "Open cart, 1 items"
        /** The notes under the cart are one text: the discount of the plan, then that nothing is reserved. */
        const val CART_NOTE =
            "Plan discount 5%\nNothing is reserved. Items in your cart can still be redeemed by someone else."
    }
}
