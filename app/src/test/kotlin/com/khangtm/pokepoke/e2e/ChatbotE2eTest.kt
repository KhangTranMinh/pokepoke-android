package com.khangtm.pokepoke.e2e

import android.content.Context
import android.os.Looper
import android.provider.Settings
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.navigation3.runtime.NavKey
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.feature.chatbot.api.ChatbotNavKey
import com.khangtm.pokepoke.feature.credit.api.CreditNavKey
import com.khangtm.pokepoke.feature.details.api.DetailsNavKey
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.feature.me.api.MeNavKey
import com.khangtm.pokepoke.ui.translation.R
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.Shadows.shadowOf

/** The chatbot in the whole app (docs/tasks.md T43, T44). */
@HiltAndroidTest
class ChatbotE2eTest : E2eTest() {

    private fun start(path: String? = null, signedIn: Boolean = true, chatbot: Boolean = true, quiz: Boolean = false) {
        markOnboardingSeen()
        if (signedIn) seedSession()
        // Tests run without the application class, so nothing loads the flags at start: save the ones needed.
        val flags = mapOf("chatbot" to chatbot, "credit_balance" to true, "quiz" to quiz)
        runBlocking {
            val store = keyValueStores.create("feature_flags")
            flags.forEach { (name, enabled) -> store.putBoolean(name, enabled) }
        }
        backend.features = flags
        // Reduced motion: answers appear at once (the typing itself is tested on a virtual clock).
        Settings.Global.putFloat(
            ApplicationProvider.getApplicationContext<Context>().contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            0f,
        )
        launch(path?.let(::deepLink))
    }

    private fun waitForStack(vararg keys: NavKey) = waitFor("the back stack ${keys.toList()}") {
        shadowOf(Looper.getMainLooper()).idle()
        backStack() == keys.toList()
    }

    private fun buttons() =
        compose.onAllNodesWithContentDescription(string(R.string.chatbot_open)).fetchSemanticsNodes().size

    private fun count(text: String) = compose.onAllNodesWithText(text).fetchSemanticsNodes().size

    private fun ask(text: String) {
        compose.onNode(hasSetTextAction()).performTextInput(text)
        compose.onNode(hasSetTextAction()).performImeAction()
    }

    private fun sent(field: String) = backend.chatbotBodies.map { it.getValue(field).jsonPrimitive.content }

    @Test
    fun `signed out the button goes to Login, then to the chatbot, and Back returns to Home`() {
        start(signedIn = false)
        waitForDescription(string(R.string.chatbot_open))

        description(string(R.string.chatbot_open)).performClick()
        waitForStack(HomeNavKey, LoginNavKey(pending = NavRequest.Push(ChatbotNavKey)))
        assertEquals(0, buttons())
        assertEquals(0, backend.calls.count { "/v1/chatbot" in it })
        signIn()

        waitForText("Chào bạn! Mình là trợ lý Pokémon.")
        assertEquals(listOf(HomeNavKey, ChatbotNavKey), backStack())
        assertEquals(0, buttons())

        ask("Pikachu tiến hóa thành gì")
        // The evolution chain of the answer.
        waitForText("Pichu")
        waitFor("the balance to be saved") {
            shadowOf(Looper.getMainLooper()).idle()
            runBlocking { keyValueStores.create("credit").observeString("balance").first() } == "19|0190d0f2-aaaa"
        }
        waitForText(string(R.string.chatbot_balance, 19))

        checkNotNull(scenario).recreate()
        waitForText("Pichu")
        scenario?.onActivity { it.navigator.execute(NavRequest.Push(CreditNavKey)) }
        waitForStack(HomeNavKey, ChatbotNavKey, CreditNavKey)
        waitForText(string(R.string.credit_history_title))
        scenario?.onActivity { it.navigator.goBack() }
        waitForText("Pichu")
        assertEquals(1, backend.calls.count { it == "GET /v1/chatbot/intro" })

        scenario?.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        waitForStack(HomeNavKey)
        waitForDescription(string(R.string.chatbot_open))
    }

    @Test
    fun `a question that failed is retried with the same messageId, the next one has its own and the context`() {
        start("chatbot")
        waitForText("Chào bạn! Mình là trợ lý Pokémon.")
        assertEquals(listOf(HomeNavKey, ChatbotNavKey), backStack())
        backend.failChatbotOnce = true

        ask("Pikachu hệ gì")
        waitForText(string(R.string.chatbot_not_sent))
        text(string(R.string.ui_retry)).performClick()
        waitForText("Chuỗi tiến hóa của Pikachu:")
        ask("còn chỉ số")
        waitFor("the second answer") {
            shadowOf(Looper.getMainLooper()).idle()
            backend.chatbotBodies.size == 3 && count(string(R.string.chatbot_typing)) == 0
        }

        val ids = sent("messageId")
        assertEquals(ids[0], ids[1])
        assertTrue(ids[2] != ids[0])
        assertEquals(listOf("", "", "eyJwIjoyNX0"), sent("context"))
    }

    @Test
    fun `a Pokemon of an answer opens its details once, Back shows the same conversation at the same place`() {
        backend.chatbotBubbles = listOf("image", "stats", "compare", "pokemon_card")
        start("chatbot")
        waitForText("Chào bạn! Mình là trợ lý Pokémon.")
        ask("Pikachu")
        waitFor("the answer") {
            shadowOf(Looper.getMainLooper()).idle()
            backend.chatbotBodies.size == 1 && count(string(R.string.chatbot_typing)) == 0
        }
        val card = compose.onAllNodes(hasText("#0025") and hasClickAction()).onLast()
        // The answer is one item of the list: scroll inside it, down to the card at its end.
        card.performScrollTo()
        compose.waitForIdle()
        card.assertIsDisplayed()
        val before = card.getBoundsInRoot()
        card.performClick()
        waitForStack(HomeNavKey, ChatbotNavKey, DetailsNavKey(25))
        waitForDescription(string(R.string.details_add_favourite))
        scenario?.onActivity { it.onBackPressedDispatcher.onBackPressed() }

        waitForStack(HomeNavKey, ChatbotNavKey)
        waitFor("the conversation") {
            compose.onAllNodes(hasText("#0025") and hasClickAction()).fetchSemanticsNodes().isNotEmpty()
        }
        compose.waitForIdle()
        assertEquals(before, compose.onAllNodes(hasText("#0025") and hasClickAction()).onLast().getBoundsInRoot())
        assertEquals(1, backend.calls.count { it == "POST /v1/chatbot" })
    }

    @Test
    fun `with the flag off there is no button and the deeplink ends on Home`() {
        start("chatbot", chatbot = false)

        waitForStack(HomeNavKey)
        waitForText("Bulbasaur")
        assertEquals(0, buttons())
        assertEquals(0, backend.calls.count { "/v1/chatbot" in it })
    }

    @Test
    fun `the button is on every tab and never covers the last row`() {
        // With the quiz on there is a card, so the Explore tab shows too.
        start("me", quiz = true)
        waitForText("Ash")
        waitForDescription(string(R.string.chatbot_open))

        listOf(R.string.explore_tab, R.string.favourite_tab, R.string.home_tab, R.string.me_tab).forEach {
            tab(it).performClick()
            compose.waitForIdle()
            waitForDescription(string(R.string.chatbot_open))
        }
        waitForStack(MeNavKey)

        val last = scrollToText(string(R.string.me_logout))
        // All the way to the end of the list.
        repeat(3) { compose.onNode(hasScrollToNodeAction()).performTouchInput { swipeUp() } }
        compose.waitForIdle()
        val row = last.getBoundsInRoot()
        val button = description(string(R.string.chatbot_open)).getBoundsInRoot()
        assertTrue("$row is under $button", row.bottom <= button.top)
    }
}
