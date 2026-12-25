package com.khangtm.pokepoke.e2e

import android.os.Looper
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.feature.auth.api.LoginNavKey
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.details.api.DetailsNavKey
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.quiz.api.QuizNavKey
import com.khangtm.pokepoke.ui.translation.R
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast

/** The quiz in the whole app (docs/tasks.md T41). */
@HiltAndroidTest
class QuizE2eTest : E2eTest() {

    private fun open(path: String, signedIn: Boolean = true) {
        markOnboardingSeen()
        if (signedIn) seedSession()
        // Tests run without the application class, so nothing loads the flags at start: save the ones needed.
        runBlocking {
            val store = keyValueStores.create("feature_flags")
            store.putBoolean("quiz", true)
            store.putBoolean("credit_balance", true)
        }
        backend.features = mapOf("quiz" to true, "credit_balance" to true)
        launch(deepLink(path))
    }

    private fun waitForStack(vararg keys: NavKey) = waitFor("the back stack ${keys.toList()}") {
        shadowOf(Looper.getMainLooper()).idle()
        backStack() == keys.toList()
    }

    /** The test screen is tiny: everything below the silhouette needs a scroll before a click. */
    private fun scrolled(label: String): SemanticsNodeInteraction = text(label).performScrollTo()

    private fun waitForQuestion() = waitForText("Raichu")

    private fun count(text: String) = compose.onAllNodesWithText(text).fetchSemanticsNodes().size

    private fun loads() = backend.calls.count { it.startsWith("GET /v1/quizzes/random") }

    @Test
    fun `signed out the card goes to Login, then to the quiz, and Back returns to Explore`() {
        open("explore", signedIn = false)
        waitForText(string(R.string.quiz_card_title))

        scrolled(string(R.string.quiz_card_title)).performClick()
        waitForStack(ExploreNavKey, LoginNavKey(pending = NavRequest.Push(QuizNavKey)))
        assertEquals(0, loads())
        signIn()

        waitForQuestion()
        assertEquals(listOf(ExploreNavKey, QuizNavKey), backStack())
        scenario?.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        waitForStack(ExploreNavKey)
    }

    @Test
    fun `the deeplink opens the quiz, the balance reaches the Me tab, rotation and Details keep the answer`() {
        open("quiz")
        waitForQuestion()
        assertEquals(listOf(ExploreNavKey, QuizNavKey), backStack())

        scrolled("Pikachu").performClick()
        waitForText(string(R.string.quiz_next))
        waitFor("the balance to be saved") {
            shadowOf(Looper.getMainLooper()).idle()
            runBlocking { keyValueStores.create("credit").observeString("balance").first() } == "30|0190d0f2-aaaa"
        }
        waitForText(string(R.string.quiz_balance, 30))

        checkNotNull(scenario).recreate()
        waitForText(string(R.string.quiz_next))

        scrolled(string(R.string.quiz_view_pokemon)).performClick()
        waitForDetails()
        assertEquals(listOf(ExploreNavKey, QuizNavKey, DetailsNavKey(25)), backStack())
        scenario?.onActivity { it.navigator.goBack() }
        waitForText(string(R.string.quiz_next))
        assertEquals(1, count(string(R.string.quiz_answer_is, "Pikachu")))
        assertEquals(1, loads())
        assertEquals(1, backend.calls.count { it == "POST /v1/quizzes/101/answer" })

        scenario?.onActivity { it.navigator.execute(NavRequest.ResetTo(listOf(ProfileNavKey))) }
        waitForText("30")
    }

    @Test
    fun `the flag switched off mid quiz leaves the screen with the paused notice`() {
        open("quiz")
        waitForQuestion()
        backend.disabledApi = "quiz"
        backend.features = mapOf("quiz" to false, "credit_balance" to true)

        scrolled("Pikachu").performClick()

        // Back to Explore, whose tab then hides for lack of a card: Home.
        waitForStack(HomeNavKey)
        waitFor("the paused notice") {
            shadowOf(Looper.getMainLooper()).idle()
            ShadowToast.getTextOfLatestToast() == string(R.string.featureflag_paused)
        }
        assertEquals(0, count(string(R.string.explore_tab)))
    }

    @Test
    fun `the deeplink with the flag off ends on Home`() {
        markOnboardingSeen()
        seedSession()
        backend.features = mapOf("quiz" to false)

        launch(deepLink("quiz"))

        waitForStack(HomeNavKey)
        waitForText("Bulbasaur")
        assertEquals(0, loads())
    }
}
