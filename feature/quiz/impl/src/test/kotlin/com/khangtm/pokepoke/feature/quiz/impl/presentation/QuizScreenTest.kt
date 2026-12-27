package com.khangtm.pokepoke.feature.quiz.impl.presentation

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import com.khangtm.pokepoke.ui.translation.R
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class QuizScreenTest {

    private val images = FakeImages()
    private val actions = mutableListOf<QuizUiAction>()

    @Before
    fun installImages() = images.install()

    private fun string(id: Int, vararg args: Any): String =
        ApplicationProvider.getApplicationContext<Context>().getString(id, *args)

    private fun ComposeUiTest.show(state: QuizUiState) = setContent {
        PokeTheme { QuizScreen(state, onAction = { actions += it }) }
    }

    private fun spoken(id: Int) = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, string(id))

    private fun ComposeUiTest.countOf(text: String) = onAllNodesWithText(text, substring = true).fetchSemanticsNodes().size

    private fun ComposeUiTest.descriptions(text: String) =
        onAllNodesWithContentDescription(text, substring = true, ignoreCase = true).fetchSemanticsNodes().size

    @Test
    fun `playing shows the counters and four names in the order of the server, nothing about the answer`() = runComposeUiTest {
        show(QuizSamples.playing)

        onNodeWithText(string(R.string.quiz_today, 4, 10)).assertIsDisplayed()
        onNodeWithText(string(R.string.quiz_balance, 30)).assertIsDisplayed()
        onNodeWithContentDescription(string(R.string.quiz_silhouette)).assertExists()
        assertEquals(0, descriptions("pikachu"))
        assertEquals(listOf(QuizSamples.SILHOUETTE_URL), images.requested.distinct())
        val tops = listOf("Raichu", "Pikachu", "Mr Mime", "Jolteon")
            .map { onNodeWithText(it).fetchSemanticsNode().boundsInRoot }
            .map { it.top to it.left }
        assertEquals(tops.sortedWith(compareBy({ it.first }, { it.second })), tops)
        onNodeWithText("Pikachu").performScrollTo().assertIsEnabled().performClick()
        assertEquals(listOf<QuizUiAction>(QuizUiAction.Choose(2)), actions)
    }

    @Test
    fun `a wrong option is locked and says so, with the tries left`() = runComposeUiTest {
        show(QuizSamples.wrongRetry)

        onNodeWithText("Raichu").assertIsNotEnabled().assert(spoken(R.string.quiz_option_wrong))
        onNodeWithText("Pikachu").assertIsEnabled()
        onNodeWithText(string(R.string.quiz_attempts_left, 1)).assertExists()
    }

    @Test
    fun `sending locks all four`() = runComposeUiTest {
        show(QuizSamples.sending)

        listOf("Raichu", "Pikachu", "Mr Mime", "Jolteon").forEach { onNodeWithText(it).assertIsNotEnabled() }
        onNodeWithText("Pikachu").assert(spoken(R.string.quiz_option_sending))
    }

    @Test
    fun `after a send error there is only Retry`() = runComposeUiTest {
        show(QuizSamples.sendFailed)

        listOf("Raichu", "Pikachu", "Mr Mime", "Jolteon").forEach { onNodeWithText(it).assertIsNotEnabled() }
        onNodeWithText(string(R.string.ui_error_no_connection_message)).assertExists()
        onNodeWithText(string(R.string.ui_retry)).performScrollTo().performClick()
        assertEquals(listOf<QuizUiAction>(QuizUiAction.RetrySend), actions)
    }

    @Test
    fun `correct reveals the name and the credit earned, with Next and View Pokemon`() = runComposeUiTest {
        show(QuizSamples.correct)

        onNodeWithText(string(R.string.quiz_correct), substring = true)
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion))
        assertEquals(1, countOf(string(R.string.quiz_answer_is, "Pikachu")))
        assertEquals(1, countOf(string(R.string.quiz_earned, 10)))
        onNodeWithContentDescription("Pikachu").assertExists()
        onNodeWithText("Pikachu").assert(spoken(R.string.quiz_option_correct))
        onNodeWithText(string(R.string.quiz_view_pokemon)).performScrollTo().performClick()
        onNodeWithText(string(R.string.quiz_next)).performScrollTo().performClick()
        assertEquals(listOf(QuizUiAction.ViewPokemon, QuizUiAction.Next), actions)
    }

    @Test
    fun `wrong shows the right name and no credit`() = runComposeUiTest {
        show(QuizSamples.wrong)

        assertEquals(1, countOf(string(R.string.quiz_wrong)))
        assertEquals(0, countOf("+"))
        onNodeWithText("Raichu").assert(spoken(R.string.quiz_option_wrong))
        onNodeWithText("Pikachu").assert(spoken(R.string.quiz_option_correct))
    }

    @Test
    fun `the silhouette stays, also for TalkBack, until the coloured image has loaded`() = runComposeUiTest {
        val artwork = CompletableDeferred<Unit>()
        images.held[QuizSamples.ARTWORK_URL] = artwork
        show(QuizSamples.correct)

        onNodeWithContentDescription(string(R.string.quiz_silhouette)).assertExists()
        artwork.complete(Unit)
        waitForIdle()

        onNodeWithContentDescription("Pikachu").assertExists()
    }

    @Test
    fun `the next quiz shows none of the last one, and its silhouette was fetched ahead`() = runComposeUiTest {
        val next = "https://example.invalid/images/quiz/next.png"
        val first = QuizSamples.correct.content as QuizContent.Question
        val state = mutableStateOf(QuizSamples.correct.copy(content = first.copy(nextImageUrl = next)))
        setContent { PokeTheme { QuizScreen(state.value, onAction = {}) } }
        waitForIdle()
        assertEquals(true, next in images.requested)

        val playing = QuizSamples.playing.content as QuizContent.Question
        state.value = QuizSamples.playing.copy(content = playing.copy(quiz = playing.quiz.copy(id = 102, imageUrl = next)))
        waitForIdle()

        onNodeWithContentDescription(string(R.string.quiz_silhouette)).assertExists()
        assertEquals(0, descriptions("pikachu"))
    }

    @Test
    fun `a silhouette that fails can be loaded again`() = runComposeUiTest {
        images.failing += QuizSamples.SILHOUETTE_URL
        show(QuizSamples.playing)
        onNodeWithText(string(R.string.ui_retry)).assertIsDisplayed()

        images.failing.clear()
        onNodeWithText(string(R.string.ui_retry)).performClick()
        waitForIdle()

        assertEquals(0, countOf(string(R.string.ui_retry)))
        assertEquals(2, images.requested.size)
    }

    @Test
    fun `a coloured image that fails can be loaded again, the silhouette staying until then`() = runComposeUiTest {
        images.failing += QuizSamples.ARTWORK_URL
        show(QuizSamples.correct)
        onNodeWithContentDescription(string(R.string.quiz_silhouette)).assertExists()

        images.failing.clear()
        onNodeWithText(string(R.string.ui_retry)).performScrollTo().performClick()
        waitForIdle()

        assertEquals(0, countOf(string(R.string.ui_retry)))
        onNodeWithContentDescription("Pikachu").assertExists()
    }

    @Test
    fun `daily limit counts down, the button is there only at 0`() = runComposeUiTest {
        val state = mutableStateOf(QuizSamples.dailyLimit)
        setContent { PokeTheme { QuizScreen(state.value, onAction = { actions += it }) } }
        onNodeWithText(string(R.string.quiz_daily_limit_title)).assertIsDisplayed()
        onNodeWithText(string(R.string.quiz_countdown, "05:00:09")).assertIsDisplayed()
        assertEquals(0, countOf(string(R.string.quiz_reload)))

        state.value = QuizSamples.dailyLimitOver
        onNodeWithText(string(R.string.quiz_reload)).performClick()

        assertEquals(listOf<QuizUiAction>(QuizUiAction.Reload), actions)
    }

    @Test
    fun `loading, error, no quiz and back`() = runComposeUiTest {
        val state = mutableStateOf(QuizSamples.loading)
        setContent { PokeTheme { QuizScreen(state.value, onAction = { actions += it }) } }
        onNodeWithContentDescription(string(R.string.ui_loading)).assertIsDisplayed()

        state.value = QuizSamples.error
        onNodeWithText(string(R.string.ui_retry)).performClick()
        state.value = QuizSamples.noQuiz
        onNodeWithText(string(R.string.quiz_no_quiz_title)).assertIsDisplayed()
        onNodeWithContentDescription(string(R.string.designsystem_back)).performClick()

        assertEquals(listOf(QuizUiAction.Reload, QuizUiAction.Back), actions)
    }
}
