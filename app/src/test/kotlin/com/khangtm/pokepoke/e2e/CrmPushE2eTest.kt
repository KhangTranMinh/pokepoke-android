package com.khangtm.pokepoke.e2e

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.Intent
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.performClick
import com.google.firebase.messaging.RemoteMessage
import com.khangtm.pokepoke.MainActivity
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.push.impl.message.RandomPokemonMessagingService
import com.khangtm.pokepoke.ui.translation.R
import dagger.hilt.android.testing.HiltAndroidTest
import javax.inject.Inject
import kotlin.concurrent.thread
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf

/** The push token per user, CRM pushes and the switch for promotional messages (T56), with the whole app. */
@HiltAndroidTest
class CrmPushE2eTest : E2eTest() {

    @Inject internal lateinit var tokens: FakePushTokenSource

    private val manager get() = context.getSystemService(NotificationManager::class.java)
    private val messageId = "0190d0f2-1111-7222-8333-444455556666"
    private val put = """PUT {"token":"fcm-token-1"}"""

    private fun service() = Robolectric.buildService(RandomPokemonMessagingService::class.java).create().get()

    private fun receive(link: String = "me") {
        shadowOf(context as Application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val data = mapOf(
            "type" to "crm_message", "messageId" to messageId, "category" to "promotion",
            "title" to "Cart", "body" to "Something waits.", "imageUrl" to "", "link" to link,
        )
        val message = RemoteMessage.Builder("x").apply { data.forEach { (k, v) -> addData(k, v) } }.build()
        service().onMessageReceived(message)
    }

    private fun tapIntent(): Intent {
        val notification = checkNotNull(shadowOf(manager).allNotifications.singleOrNull()) { "expected one notification" }
        return Intent(shadowOf(notification.contentIntent).savedIntent).setClass(context, MainActivity::class.java)
    }

    private fun waitForTokenCalls(vararg calls: String) =
        waitFor("the token calls ${calls.toList()}, got ${backend.pushTokenCalls}") {
            runMainLooper()
            backend.pushTokenCalls == calls.toList()
        }

    private fun openSignedIn(link: String = "me") {
        markOnboardingSeen()
        seedSession()
        launch(deepLink(link))
    }

    private val opened = """push_opened {"messageId":"$messageId"}"""

    private fun opens() = queued().count { it == opened }

    @Test
    fun `registered on open, removed before the logout, registered again at the next sign-in`() {
        openSignedIn()
        waitForTokenCalls(put)

        scrollToText(string(R.string.profile_logout)).performClick()
        waitForText(string(R.string.profile_logout_confirm_title))
        compose.onNode(hasText(string(R.string.profile_logout)) and hasAnyAncestor(isDialog())).performClick()
        waitForTokenCalls(put, "DELETE")
        waitFor("the logout call") {
            runMainLooper()
            backend.calls.any { it == "POST /v1/auth/logout" }
        }
        val calls = backend.calls.toList()
        assertTrue(calls.toString(), calls.indexOfFirst { it.endsWith("/push-token") && it.startsWith("DELETE") } < calls.indexOf("POST /v1/auth/logout"))

        waitForText(string(R.string.profile_login_action))
        // Signed out on screen. The sign-out resets the Me tab only after the last cleaner, at a time the test cannot
        // see, and that reset would cancel a sign-in already started: a new activity has no reset on its way.
        waitForText(string(R.string.profile_login_action))
        checkNotNull(scenario).close()
        launch(deepLink("me"))
        waitForText(string(R.string.profile_login_action))
        text(string(R.string.profile_login_action)).performClick()
        signIn()
        waitForTokenCalls(put, "DELETE", put)
    }

    @Test
    fun `a new token of FCM is sent`() {
        openSignedIn()
        waitForTokenCalls(put)

        tokens.token = "fcm-token-2"
        // FCM calls on a thread of its own. On the main thread this test would wait for itself.
        val service = service()
        thread { service.onNewToken("fcm-token-2") }

        waitForTokenCalls(put, """PUT {"token":"fcm-token-2"}""")
    }

    @Test
    fun `a push while signed out shows nothing`() {
        receive()

        assertTrue(shadowOf(manager).allNotifications.isEmpty())
    }

    @Test
    fun `a tap on a cold start opens the link and is recorded once`() {
        markOnboardingSeen()
        seedSession()
        receive()
        receive()

        launch(tapIntent())

        waitFor("the link") {
            runMainLooper()
            backStack() == listOf(ProfileNavKey)
        }
        waitFor("push_opened, got ${queued()}") {
            runMainLooper()
            opens() == 1
        }
    }

    @Test
    fun `a tap while the app is open, with no link, keeps the screen and is recorded`() {
        openSignedIn("home")
        waitForText("Bulbasaur")
        receive(link = "")

        val tap = tapIntent()
        checkNotNull(scenario).onActivity { activity -> callNewIntent(activity, tap) }

        waitFor("push_opened, got ${queued()}") {
            runMainLooper()
            opens() == 1
        }
        assertEquals(listOf(HomeNavKey), backStack())
    }

    private fun callNewIntent(activity: MainActivity, intent: Intent) {
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().callActivityOnNewIntent(activity, intent)
    }

    @Test
    fun `the switch for promotional messages reads and saves the choice`() {
        runBlocking { keyValueStores.create("feature_flags").putBoolean("inapp", true) }
        backend.features = mapOf("inapp" to true)
        openSignedIn()

        waitFor("the saved choice") {
            runMainLooper()
            backend.calls.any { it == "GET /v1/me/message-preferences" }
        }
        scrollToText(string(R.string.profile_promotions)).performClick()

        waitFor("the save") {
            runMainLooper()
            !backend.promotions
        }
    }
}
