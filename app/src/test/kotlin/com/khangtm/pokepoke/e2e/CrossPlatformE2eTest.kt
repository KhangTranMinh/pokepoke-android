package com.khangtm.pokepoke.e2e

import android.os.Looper
import androidx.compose.ui.test.performClick
import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.crossplatform.api.CrossPlatformDemoNavKey
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.ui.translation.R
import dagger.hilt.android.testing.HiltAndroidTest
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.SocketEffect
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast

/**
 * The Compose Multiplatform page in the whole app (docs/tasks.md T39): the real library, the real `HostApi` over the
 * app's OkHttp. The texts of the page are the library's own.
 */
@HiltAndroidTest
class CrossPlatformE2eTest : E2eTest() {

    @Inject lateinit var client: OkHttpClient

    private val pageStack = listOf(HomeNavKey, CrossPlatformDemoNavKey)

    private val loginStack
        get() = listOf(HomeNavKey, LoginNavKey(pending = NavRequest.ResetTo(pageStack)))

    private fun openPage() {
        markOnboardingSeen()
        seedSession()
        // Saved like after an earlier start (tests run without the application class). Without it the gate waits at
        // most 3 s for the server, on a clock the test runs ahead of the real network.
        runBlocking { keyValueStores.create("feature_flags").putBoolean(FLAG, true) }
        backend.features = mapOf(FLAG to true)
        launch(deepLink("debug/cross-platform"))
        waitForText(PAGE_TITLE)
        // The load of the flags that the gate started must be over, or it would be taken for a request of the page.
        waitFor("the flags to be loaded") { featureCalls() == 1 }
        assertEquals(pageStack, backStack())
    }

    private fun callFeatures() = text("Call v1/features").performClick()

    private fun featureCalls() = backend.calls.count { it == "GET /v1/features" }

    private fun runningPageCalls() = client.dispatcher.runningCalls()
        .filter { it.request().url.encodedPath == "/v1/features" }

    /** The login and the logout continue on the main looper, which nothing else runs while the test waits. */
    private fun waitForStack(expected: List<NavKey>) = waitFor("the back stack $expected") {
        shadowOf(Looper.getMainLooper()).idle()
        backStack() == expected
    }

    @Test
    fun `the deeplink opens the page, which calls the backend through the app`() {
        openPage()
        val before = featureCalls()

        callFeatures()

        waitForText("Status: 200")
        assertEquals(before + 1, featureCalls())
    }

    @Test
    fun `an expired access token is refreshed and the page gets a normal answer`() {
        openPage()
        backend.featuresUnauthorizedOnce = "token_expired"

        callFeatures()

        waitForText("Status: 200")
        assertEquals(1, backend.calls.count { it == "POST /v1/auth/refresh" })
        assertEquals(pageStack, backStack())
    }

    @Test
    fun `an ended session closes the page, opens Login and comes back after signing in`() {
        openPage()
        backend.featuresUnauthorizedOnce = "unauthorized"

        callFeatures()

        val pending = LoginNavKey(pending = NavRequest.Push(CrossPlatformDemoNavKey))
        waitForStack(listOf(HomeNavKey, pending))

        signIn()

        waitForText(PAGE_TITLE)
        assertEquals(pageStack, backStack())
    }

    @Test
    fun `server errors reach the page as they are`() {
        openPage()
        listOf(404, 500, 503).forEach { code ->
            backend.featuresAnswer = MockResponse.Builder().code(code).body("{}").build()

            callFeatures()

            waitForText("Status: $code")
        }
        assertEquals(pageStack, backStack())
    }

    @Test
    fun `without network the page says so`() {
        openPage()
        backend.featuresAnswer = MockResponse.Builder().onResponseStart(SocketEffect.CloseSocket()).build()

        callFeatures()

        waitForText("No network")
    }

    @Test
    fun `system back leaves the page and cancels its request`() {
        openPage()
        backend.featuresAnswer = MockResponse.Builder().headersDelay(30, TimeUnit.SECONDS).body("{}").build()
        callFeatures()
        waitFor("the request of the page") { runningPageCalls().size == 1 }
        val call = runningPageCalls().single()

        scenario?.onActivity { it.onBackPressedDispatcher.onBackPressed() }

        waitFor("the call to be cancelled") {
            shadowOf(Looper.getMainLooper()).idle()
            call.isCanceled()
        }
        assertEquals(listOf<NavKey>(HomeNavKey), backStack())
    }

    @Test
    fun `the close button of the page goes back and cancels its request`() {
        openPage()
        backend.featuresAnswer = MockResponse.Builder().headersDelay(30, TimeUnit.SECONDS).body("{}").build()
        callFeatures()
        waitFor("the request of the page") { runningPageCalls().size == 1 }
        val call = runningPageCalls().single()

        text("Close").performClick()

        waitFor("the call to be cancelled") {
            shadowOf(Looper.getMainLooper()).idle()
            call.isCanceled()
        }
        assertEquals(listOf<NavKey>(HomeNavKey), backStack())
    }

    @Test
    fun `signed out, the deeplink asks to sign in first`() {
        markOnboardingSeen()
        backend.features = mapOf(FLAG to true)

        runBlocking { keyValueStores.create("feature_flags").putBoolean(FLAG, true) }

        launch(deepLink("debug/cross-platform"))
        waitForStack(loginStack)
        signIn()

        waitForText(PAGE_TITLE)
        assertEquals(pageStack, backStack())
    }

    @Test
    fun `with the flag off the deeplink ends on Home with a notice`() {
        markOnboardingSeen()
        seedSession()
        backend.features = mapOf(FLAG to false)

        launch(deepLink("debug/cross-platform"))

        waitForText("Bulbasaur")
        waitFor("the paused notice") {
            shadowOf(Looper.getMainLooper()).idle()
            ShadowToast.getTextOfLatestToast() == string(R.string.featureflag_paused)
        }
        assertEquals(listOf<NavKey>(HomeNavKey), backStack())
    }

    private companion object {
        const val FLAG = "cross_platform_demo"
        const val PAGE_TITLE = "Rewards (trial)"
    }
}
