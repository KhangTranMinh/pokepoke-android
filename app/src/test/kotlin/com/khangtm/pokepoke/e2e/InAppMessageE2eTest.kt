package com.khangtm.pokepoke.e2e

import android.os.Looper
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.performClick
import dagger.hilt.android.testing.HiltAndroidTest
import com.khangtm.pokepoke.feature.me.api.MeNavKey
import com.khangtm.pokepoke.ui.translation.R
import java.time.Duration
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.Shadows.shadowOf

/** In-app messages (T55) with the whole app: loaded on open and on the header, shown once, the link as a deeplink. */
@HiltAndroidTest
class InAppMessageE2eTest : E2eTest() {

    private val message = """{"id":"m1","category":"promotion","template":"popup","title":"Out of credit",
        "body":"Play to earn more.","imageUrl":null,"buttonText":"Have a look","link":"me",
        "expiresAt":"2099-01-01T00:00:00Z"}"""

    private fun openHome() {
        markOnboardingSeen()
        seedSession()
        runBlocking { keyValueStores.create("feature_flags").putBoolean("inapp_message", true) }
        backend.features = mapOf("inapp_message" to true)
        launch(deepLink("home"))
        waitForText("Bulbasaur")
    }

    private fun waitForActions(vararg actions: String) = waitFor("the actions ${actions.toList()}, got ${backend.inAppMessageActions}") {
        runMainLooper()
        backend.inAppMessageActions == actions.toList()
    }

    @Test
    fun `shown over the app, kept through a rotation, and its button opens the link`() {
        backend.inAppMessages = listOf(message)
        openHome()

        waitForText("Out of credit")
        waitForActions("""m1 {"action":"shown"}""")

        checkNotNull(scenario).recreate()
        waitForText("Out of credit")
        text("Have a look").performClick()

        waitFor("the link") {
            runMainLooper()
            backStack() == listOf(MeNavKey)
        }
        waitForActions("""m1 {"action":"shown"}""", """m1 {"action":"clicked"}""")
        text("Out of credit").assertDoesNotExist()
    }

    @Test
    fun `the header of a response brings the message`() {
        openHome()
        waitFor("the first load") {
            runMainLooper()
            backend.calls.any { it == "GET /v1/me/inapp-messages" }
        }
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(11))

        backend.inAppMessages = listOf(message)
        backend.inAppMessagePending = true
        tab(R.string.me_tab).performClick()

        waitForText("Out of credit")
        text("Out of credit").assertExists()
        compose.onNode(hasContentDescription(string(R.string.inappmessage_close))).performClick()
        waitForActions("""m1 {"action":"shown"}""", """m1 {"action":"dismissed"}""")
        assertEquals(2, backend.calls.count { it == "GET /v1/me/inapp-messages" })
    }
}
