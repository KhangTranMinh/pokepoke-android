package com.khangtm.pokepoke.e2e

import android.content.Intent
import android.os.Looper
import androidx.test.platform.app.InstrumentationRegistry
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import com.google.firebase.messaging.RemoteMessage
import com.khangtm.pokepoke.MainActivity
import com.khangtm.pokepoke.feature.analytics.api.AnalyticsStarter
import com.khangtm.pokepoke.feature.push.impl.message.RandomPokemonMessagingService
import com.khangtm.pokepoke.ui.translation.R
import dagger.hilt.android.testing.HiltAndroidTest
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf

/** Usage events in the whole app (docs/tasks.md T38). */
@HiltAndroidTest
class AnalyticsE2eTest : E2eTest() {

    @Inject lateinit var starter: AnalyticsStarter

    /** Tests run without the application class: what it does for analytics. */
    private fun startAnalytics() {
        runBlocking { keyValueStores.create("feature_flags").putBoolean("event_tracking", true) }
        InstrumentationRegistry.getInstrumentation().runOnMainSync { starter.start() }
    }

    /** Read beside Room, which may not have created the table yet: then nothing is queued. */
    private fun queued(): List<String> {
        if (!context.getDatabasePath("analytics.db").exists()) return emptyList()
        return context.openOrCreateDatabase("analytics.db", 0, null).use { db ->
            val created = db.rawQuery("SELECT 1 FROM sqlite_master WHERE name = 'queued_event'", null).use { it.moveToFirst() }
            if (!created) return@use emptyList()
            db.rawQuery("SELECT name, properties FROM queued_event ORDER BY rowid", null).use { cursor ->
                generateSequence { if (cursor.moveToNext()) cursor.getString(0) + " " + cursor.getString(1) else null }.toList()
            }
        }
    }

    private fun screen(name: String) = """screen_viewed {"screen":"$name"}"""

    private fun waitForQueue(vararg expected: String) = waitFor("the queue ${expected.toList()}, is ${queued()}") {
        shadowOf(Looper.getMainLooper()).idle()
        queued() == expected.toList()
    }

    private fun sharingDisabled(): Boolean =
        runBlocking { keyValueStores.create("analytics").observeBoolean("sharing_disabled").first() == true }

    private fun JsonObject.text(key: String) = getValue(key).jsonPrimitive.content

    @Test
    fun `screens are recorded once, not again by recreation or the background`() {
        markOnboardingSeen()
        startAnalytics()
        launch()
        waitForText("Bulbasaur")
        waitForQueue("app_opened {}", screen("home"))

        checkNotNull(scenario).recreate()
        waitForText("Bulbasaur")
        checkNotNull(scenario).moveToState(Lifecycle.State.CREATED)
        checkNotNull(scenario).moveToState(Lifecycle.State.RESUMED)
        compose.waitForIdle()
        tab(R.string.profile_tab).performClick()

        waitForQueue("app_opened {}", screen("home"), screen("profile"))
    }

    @Test
    fun `events before and after the login are sent, and the login links them by session`() {
        markOnboardingSeen()
        startAnalytics()
        launch(deepLink("pokemon/25"))
        signIn()
        waitForDetails()
        // Home can be on top for a moment between Login and Details (LoginViewModel pops, then opens the pending
        // screen), and is then recorded too: what is asserted here does not depend on it.
        waitFor("Details in the queue") {
            shadowOf(Looper.getMainLooper()).idle()
            queued().lastOrNull() == """screen_viewed {"screen":"details","pokemonId":"25"}"""
        }
        assertEquals(listOf("app_opened {}", screen("login")), queued().take(2))

        // The 20th queued event starts a send: walk between two tabs until then.
        checkNotNull(scenario).onActivity { it.navigator.goBack() }
        waitForText("Bulbasaur")
        repeat(18) { step ->
            tab(if (step % 2 == 0) R.string.profile_tab else R.string.home_tab).performClick()
            compose.waitForIdle()
        }
        waitFor("the events to be sent") {
            shadowOf(Looper.getMainLooper()).idle()
            backend.eventBatches.isNotEmpty()
        }

        val (withBearer, events) = backend.eventBatches.first()
        assertTrue(withBearer)
        assertTrue("${events.size}", events.size >= 20)
        assertEquals((1..events.size).toList(), events.map { it.getValue("seq").jsonPrimitive.int })
        val details = events.first { it.getValue("properties").jsonObject["pokemonId"] != null }
        assertEquals(25, details.getValue("properties").jsonObject.getValue("pokemonId").jsonPrimitive.int)
        val session = events.first().text("sessionId")
        assertEquals(listOf(session), events.map { it.text("sessionId") }.distinct())
        assertEquals(session, backend.sessionIds.first { it.first == "POST /v1/auth/google" }.second)
        assertTrue(backend.installationIds.all { it != null })
    }

    @Test
    fun `turning sharing off clears the queue and removes the header`() {
        markOnboardingSeen()
        startAnalytics()
        launch(deepLink("me"))
        waitForText(string(R.string.profile_login_action))
        waitForQueue("app_opened {}", screen("profile"))

        scrollToText(string(R.string.profile_share_usage)).performClick()
        waitFor("sharing to be off and the queue empty") {
            shadowOf(Looper.getMainLooper()).idle()
            sharingDisabled() && queued().isEmpty()
        }

        val before = backend.sessionIds.size
        tab(R.string.home_tab).performClick()
        waitForText("Bulbasaur")
        assertTrue(queued().isEmpty())
        val after = backend.sessionIds.drop(before)
        assertTrue(after.isNotEmpty())
        after.forEach { assertNull(it.first, it.second) }
    }

    @Test
    fun `a tap on the push records push_opened with the topic, before the screen it opens`() {
        markOnboardingSeen()
        seedSession()
        startAnalytics()
        val message = RemoteMessage.Builder("random-pokemon-dev").apply {
            mapOf("type" to "random_pokemon", "pokemonId" to "25", "pokemonName" to "pikachu").forEach { (k, v) -> addData(k, v) }
        }.build()
        shadowOf(context as android.app.Application).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        Robolectric.buildService(RandomPokemonMessagingService::class.java).create().get().onMessageReceived(message)
        val manager = context.getSystemService(android.app.NotificationManager::class.java)
        val tap: Intent = shadowOf(shadowOf(manager).allNotifications.single().contentIntent).savedIntent

        launch(tap.setClass(context, MainActivity::class.java))
        waitForDetails()

        val push = queued().indexOfFirst { it.startsWith("push_opened") }
        val details = queued().indexOfFirst { it.contains("details") }
        assertEquals("""push_opened {"topic":"${com.khangtm.pokepoke.BuildConfig.PUSH_TOPIC}"}""", queued()[push])
        assertTrue("$push before $details", push in 0 until details)

        checkNotNull(scenario).recreate()
        waitForDetails()
        assertEquals(1, queued().count { it.startsWith("push_opened") })
    }
}
