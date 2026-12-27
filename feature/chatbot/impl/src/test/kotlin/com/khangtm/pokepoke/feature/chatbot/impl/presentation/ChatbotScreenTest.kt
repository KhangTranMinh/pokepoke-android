package com.khangtm.pokepoke.feature.chatbot.impl.presentation

import androidx.core.view.WindowInsetsCompat
import androidx.core.view.ViewCompat
import androidx.core.graphics.Insets
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotPokemon
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotCompareSide
import com.khangtm.pokepoke.business.pokemon.api.StatType
import com.khangtm.pokepoke.business.pokemon.api.PokemonType
import com.khangtm.pokepoke.business.pokemon.api.PokemonSummary
import com.khangtm.pokepoke.business.pokemon.api.PokemonStat
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.khangtm.pokepoke.core.testing.ScreenshotDevices
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotAction
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotBubble
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme
import com.khangtm.pokepoke.ui.translation.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ScreenshotDevices.PHONE)
class ChatbotScreenTest {

    private val actions = mutableListOf<ChatbotUiAction>()

    private fun string(id: Int, vararg args: Any): String =
        ApplicationProvider.getApplicationContext<Context>().getString(id, *args)

    private fun ComposeUiTest.show(state: ChatbotUiState) = setContent {
        PokeTheme { ChatbotScreen(state, onAction = { actions += it }) }
    }

    private fun ComposeUiTest.count(text: String) = onAllNodesWithText(text).fetchSemanticsNodes().size

    private fun ComposeUiTest.send() = onNodeWithContentDescription(string(R.string.chatbot_send))

    @Test
    fun `shows the balance, the price, the greeting and the suggestions`() = runComposeUiTest {
        show(ChatbotSamples.greetingOnly)

        onNodeWithText(string(R.string.chatbot_balance, 20)).assertIsDisplayed()
        onNodeWithText(string(R.string.chatbot_cost, 1)).assertIsDisplayed()
        onNodeWithText("Chào bạn! Mình là trợ lý Pokémon.").assertIsDisplayed()
        send().assertIsNotEnabled()

        onNodeWithText("Pikachu hệ gì?").performClick()
        onNode(hasSetTextAction()).performTextInput("hi")
        onNode(hasSetTextAction()).performImeAction()

        assertEquals(
            listOf(
                ChatbotUiAction.Suggestion("Pikachu hệ gì?"),
                ChatbotUiAction.DraftChanged("hi"),
                ChatbotUiAction.Send,
            ),
            actions,
        )
    }

    @Test
    fun `an unknown bubble shows its fallback text`() = runComposeUiTest {
        show(ChatbotSamples.conversation)

        onNodeWithText("Pichu → Pikachu → Raichu").assertIsDisplayed()
        onNodeWithContentDescription(string(R.string.chatbot_you, "Pikachu tiến hóa thành gì")).assertIsDisplayed()
    }

    @Test
    fun `while waiting there is a typing note and the suggestions are off`() = runComposeUiTest {
        show(ChatbotSamples.sending)

        onNodeWithText(string(R.string.chatbot_typing)).assertIsDisplayed()
        onNodeWithText("Pikachu hệ gì?").assertIsNotEnabled()
        send().assertIsNotEnabled()
    }

    @Test
    fun `a question that was not sent says so and can be retried`() = runComposeUiTest {
        show(ChatbotSamples.failed)

        onNodeWithText(string(R.string.chatbot_not_sent)).assertIsDisplayed()
        onNodeWithText(string(R.string.ui_retry)).performClick()

        assertEquals(listOf<ChatbotUiAction>(ChatbotUiAction.Retry), actions)
    }

    @Test
    fun `out of credit offers the quiz and asking again, but no top up without a screen`() = runComposeUiTest {
        val answer = ChatbotItem.Bot(
            3,
            listOf(ChatbotBubble.Text("Bạn đã hết credit")),
            emptyList(),
            listOf(ChatbotAction.OPEN_QUIZ, ChatbotAction.OPEN_TOPUP),
        )
        show(ChatbotSamples.outOfCredit.copy(items = ChatbotSamples.outOfCredit.items.dropLast(1) + answer))

        assertEquals(0, count(string(R.string.chatbot_topup)))
        onNodeWithText(string(R.string.chatbot_play_quiz)).performClick()
        onNodeWithText(string(R.string.chatbot_ask_again)).performClick()

        assertEquals(listOf(ChatbotUiAction.Open(ChatbotAction.OPEN_QUIZ), ChatbotUiAction.AskAgain), actions)
    }

    @Test
    fun `with the quiz off there is no quiz button, with a top up screen there is its button`() = runComposeUiTest {
        var state by mutableStateOf(ChatbotSamples.outOfCredit.copy(availableActions = emptySet()))
        setContent { PokeTheme { ChatbotScreen(state, onAction = {}) } }
        assertEquals(0, count(string(R.string.chatbot_play_quiz)))

        val answer = ChatbotItem.Bot(3, emptyList(), emptyList(), listOf(ChatbotAction.OPEN_TOPUP))
        state = state.copy(
            items = state.items.dropLast(1) + answer,
            availableActions = setOf(ChatbotAction.OPEN_TOPUP),
        )

        onNodeWithText(string(R.string.chatbot_topup)).assertIsDisplayed()
    }

    @Test
    fun `over the limit the counter shows and send is off`() = runComposeUiTest {
        show(ChatbotSamples.tooLong)

        onNodeWithText("${ChatbotSamples.tooLong.draftLength}/200").assertIsDisplayed()
        send().assertIsNotEnabled()
    }

    @Test
    fun `the counter shows only near the limit`() = runComposeUiTest {
        var state by mutableStateOf(ChatbotSamples.greetingOnly.copy(draft = "a".repeat(150)))
        setContent { PokeTheme { ChatbotScreen(state, onAction = {}) } }
        assertEquals(0, count("150/200"))

        state = state.copy(draft = "a".repeat(151))

        onNodeWithText("151/200").assertIsDisplayed()
        send().assertIsEnabled()
    }

    @Test
    fun `the newest message is in view`() = runComposeUiTest {
        val long = (1..30).map { ChatbotItem.User(it, "question $it", SendStatus.Sent) }
        var state by mutableStateOf(ChatbotSamples.greetingOnly.copy(items = long))
        setContent { PokeTheme { ChatbotScreen(state, onAction = {}) } }
        onNodeWithText("question 30").assertIsDisplayed()

        state = state.copy(items = long + ChatbotItem.User(31, "the newest one", SendStatus.Sending))

        onNodeWithText("the newest one").assertIsDisplayed()
        onNodeWithText(string(R.string.chatbot_typing)).assertIsDisplayed()

        val answer = ChatbotItem.Bot(32, listOf(ChatbotBubble.Text("its answer")), emptyList())
        state = state.copy(items = long + ChatbotItem.User(31, "the newest one", SendStatus.Sent) + answer)

        onNodeWithText("its answer").assertIsDisplayed()
    }

    private val thirtyQuestions = ChatbotSamples.greetingOnly.copy(
        items = (1..30).map { ChatbotItem.User(it, "question $it", SendStatus.Sent) },
    )

    @Test
    fun `the newest message stays in view when the keyboard takes room from below`() =
        runAndroidComposeUiTest<ComponentActivity> {
            setContent { PokeTheme { ChatbotScreen(thirtyQuestions, onAction = {}) } }
            onNodeWithText("question 30").assertIsDisplayed()

            runOnUiThread {
                val insets = WindowInsetsCompat.Builder()
                    .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, 800))
                    .setVisible(WindowInsetsCompat.Type.ime(), true)
                    .build()
                ViewCompat.dispatchApplyWindowInsets(checkNotNull(activity).window.decorView, insets)
            }
            waitForIdle()

            onNodeWithText("question 30").assertIsDisplayed()
        }

    @Test
    fun `room taken by something else than the keyboard does not scroll the list`() = runComposeUiTest {
        var height by mutableStateOf(800.dp)
        setContent {
            PokeTheme { Box(Modifier.height(height)) { ChatbotScreen(thirtyQuestions, onAction = {}) } }
        }
        val before = onNodeWithText("question 25").getUnclippedBoundsInRoot()

        height = 700.dp

        assertEquals(before, onNodeWithText("question 25").getUnclippedBoundsInRoot())
    }

    private val pikachu = ChatbotPokemon(
        PokemonSummary(25, "pikachu", "", ""),
        listOf(PokemonType.ELECTRIC),
    )

    private fun answerWith(vararg bubbles: ChatbotBubble, reveal: Reveal? = null) = ChatbotSamples.greetingOnly.copy(
        items = listOf(ChatbotItem.User(1, "q", SendStatus.Sent), ChatbotItem.Bot(2, bubbles.toList(), emptyList())),
        reveal = reveal,
    )

    @Test
    fun `a tap on a Pokemon in a bubble asks to open it`() = runComposeUiTest {
        val actions = mutableListOf<ChatbotUiAction>()
        setContent {
            PokeTheme { ChatbotScreen(answerWith(ChatbotBubble.PokemonCard(pikachu)), onAction = { actions += it }) }
        }

        onNodeWithText("Pikachu").performClick()

        assertEquals(listOf<ChatbotUiAction>(ChatbotUiAction.OpenPokemon(25)), actions)
    }

    @Test
    fun `a bubble that has not appeared yet cannot be tapped`() = runComposeUiTest {
        val actions = mutableListOf<ChatbotUiAction>()
        val state = answerWith(
            ChatbotBubble.Text("one moment"),
            ChatbotBubble.PokemonCard(pikachu),
            reveal = Reveal(2, bubble = 0, letters = 1),
        )
        setContent { PokeTheme { ChatbotScreen(state, onAction = { actions += it }) } }

        onNodeWithText("Pikachu").performClick()

        assertEquals(emptyList<ChatbotUiAction>(), actions)
        // The whole text is there from the start, for TalkBack to read once.
        onNodeWithText("one moment").assertExists()
    }

    @Test
    fun `an answer keeps its height while it appears`() = runComposeUiTest {
        val long = ChatbotBubble.Text("a long answer ".repeat(30))
        var state by mutableStateOf(answerWith(long, ChatbotBubble.PokemonCard(pikachu), reveal = Reveal(2, 0, 0)))
        setContent { PokeTheme { ChatbotScreen(state, onAction = {}) } }
        val before = onNodeWithText("a long answer", substring = true).getUnclippedBoundsInRoot()

        state = state.copy(reveal = null)

        assertEquals(before, onNodeWithText("a long answer", substring = true).getUnclippedBoundsInRoot())
    }

    @Test
    fun `a comparison row is read with both names and a rich bubble as its text`() = runComposeUiTest {
        val side = ChatbotCompareSide(pikachu, listOf(PokemonStat(StatType.HP, 35)), 35, 4, 60)
        val compare = ChatbotBubble.Compare(side, side, "both are Pikachu")

        setContent { PokeTheme { ChatbotScreen(answerWith(compare), onAction = {}) } }

        onNodeWithContentDescription("both are Pikachu").assertExists()
        onNodeWithContentDescription("HP: Pikachu 35, Pikachu 35").assertExists()
        onNodeWithContentDescription("Height: Pikachu 0.4 m, Pikachu 0.4 m").assertExists()
    }

    @Test
    fun `a failed intro can be retried and back works while loading`() = runComposeUiTest {
        var state by mutableStateOf(ChatbotSamples.loading)
        setContent { PokeTheme { ChatbotScreen(state, onAction = { actions += it }) } }
        onNodeWithContentDescription(string(R.string.designsystem_back)).performClick()

        state = ChatbotSamples.error
        onNodeWithText(string(R.string.ui_retry)).performClick()

        assertEquals(listOf(ChatbotUiAction.Back, ChatbotUiAction.ReloadIntro), actions)
    }
}
