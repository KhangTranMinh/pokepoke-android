package com.khangtm.pokepoke.feature.chat.impl.presentation

import androidx.core.view.WindowInsetsCompat
import androidx.core.view.ViewCompat
import androidx.core.graphics.Insets
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatPokemon
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatCompareSide
import com.khangtm.pokepoke.business.domain.pokemon.model.StatType
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonType
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonStat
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
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatAction
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatBubble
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
class ChatScreenTest {

    private val actions = mutableListOf<ChatUiAction>()

    private fun string(id: Int, vararg args: Any): String =
        ApplicationProvider.getApplicationContext<Context>().getString(id, *args)

    private fun ComposeUiTest.show(state: ChatUiState) = setContent {
        PokeTheme { ChatScreen(state, onAction = { actions += it }) }
    }

    private fun ComposeUiTest.count(text: String) = onAllNodesWithText(text).fetchSemanticsNodes().size

    private fun ComposeUiTest.send() = onNodeWithContentDescription(string(R.string.chat_send))

    @Test
    fun `shows the balance, the price, the greeting and the suggestions`() = runComposeUiTest {
        show(ChatSamples.greetingOnly)

        onNodeWithText(string(R.string.chat_balance, 20)).assertIsDisplayed()
        onNodeWithText(string(R.string.chat_cost, 1)).assertIsDisplayed()
        onNodeWithText("Chào bạn! Mình là trợ lý Pokémon.").assertIsDisplayed()
        send().assertIsNotEnabled()

        onNodeWithText("Pikachu hệ gì?").performClick()
        onNode(hasSetTextAction()).performTextInput("hi")
        onNode(hasSetTextAction()).performImeAction()

        assertEquals(
            listOf(
                ChatUiAction.Suggestion("Pikachu hệ gì?"),
                ChatUiAction.DraftChanged("hi"),
                ChatUiAction.Send,
            ),
            actions,
        )
    }

    @Test
    fun `an unknown bubble shows its fallback text`() = runComposeUiTest {
        show(ChatSamples.conversation)

        onNodeWithText("Pichu → Pikachu → Raichu").assertIsDisplayed()
        onNodeWithContentDescription(string(R.string.chat_you, "Pikachu tiến hóa thành gì")).assertIsDisplayed()
    }

    @Test
    fun `while waiting there is a typing note and the suggestions are off`() = runComposeUiTest {
        show(ChatSamples.sending)

        onNodeWithText(string(R.string.chat_typing)).assertIsDisplayed()
        onNodeWithText("Pikachu hệ gì?").assertIsNotEnabled()
        send().assertIsNotEnabled()
    }

    @Test
    fun `a question that was not sent says so and can be retried`() = runComposeUiTest {
        show(ChatSamples.failed)

        onNodeWithText(string(R.string.chat_not_sent)).assertIsDisplayed()
        onNodeWithText(string(R.string.ui_retry)).performClick()

        assertEquals(listOf<ChatUiAction>(ChatUiAction.Retry), actions)
    }

    @Test
    fun `out of credit offers the quiz and asking again, but no top up without a screen`() = runComposeUiTest {
        val answer = ChatItem.Bot(
            3,
            listOf(ChatBubble.Text("Bạn đã hết credit")),
            emptyList(),
            listOf(ChatAction.OPEN_QUIZ, ChatAction.OPEN_TOPUP),
        )
        show(ChatSamples.outOfCredit.copy(items = ChatSamples.outOfCredit.items.dropLast(1) + answer))

        assertEquals(0, count(string(R.string.chat_topup)))
        onNodeWithText(string(R.string.chat_play_quiz)).performClick()
        onNodeWithText(string(R.string.chat_ask_again)).performClick()

        assertEquals(listOf(ChatUiAction.Open(ChatAction.OPEN_QUIZ), ChatUiAction.AskAgain), actions)
    }

    @Test
    fun `with the quiz off there is no quiz button, with a top up screen there is its button`() = runComposeUiTest {
        var state by mutableStateOf(ChatSamples.outOfCredit.copy(availableActions = emptySet()))
        setContent { PokeTheme { ChatScreen(state, onAction = {}) } }
        assertEquals(0, count(string(R.string.chat_play_quiz)))

        val answer = ChatItem.Bot(3, emptyList(), emptyList(), listOf(ChatAction.OPEN_TOPUP))
        state = state.copy(
            items = state.items.dropLast(1) + answer,
            availableActions = setOf(ChatAction.OPEN_TOPUP),
        )

        onNodeWithText(string(R.string.chat_topup)).assertIsDisplayed()
    }

    @Test
    fun `over the limit the counter shows and send is off`() = runComposeUiTest {
        show(ChatSamples.tooLong)

        onNodeWithText("${ChatSamples.tooLong.draftLength}/200").assertIsDisplayed()
        send().assertIsNotEnabled()
    }

    @Test
    fun `the counter shows only near the limit`() = runComposeUiTest {
        var state by mutableStateOf(ChatSamples.greetingOnly.copy(draft = "a".repeat(150)))
        setContent { PokeTheme { ChatScreen(state, onAction = {}) } }
        assertEquals(0, count("150/200"))

        state = state.copy(draft = "a".repeat(151))

        onNodeWithText("151/200").assertIsDisplayed()
        send().assertIsEnabled()
    }

    @Test
    fun `the newest message is in view`() = runComposeUiTest {
        val long = (1..30).map { ChatItem.User(it, "question $it", SendStatus.Sent) }
        var state by mutableStateOf(ChatSamples.greetingOnly.copy(items = long))
        setContent { PokeTheme { ChatScreen(state, onAction = {}) } }
        onNodeWithText("question 30").assertIsDisplayed()

        state = state.copy(items = long + ChatItem.User(31, "the newest one", SendStatus.Sending))

        onNodeWithText("the newest one").assertIsDisplayed()
        onNodeWithText(string(R.string.chat_typing)).assertIsDisplayed()

        val answer = ChatItem.Bot(32, listOf(ChatBubble.Text("its answer")), emptyList())
        state = state.copy(items = long + ChatItem.User(31, "the newest one", SendStatus.Sent) + answer)

        onNodeWithText("its answer").assertIsDisplayed()
    }

    private val thirtyQuestions = ChatSamples.greetingOnly.copy(
        items = (1..30).map { ChatItem.User(it, "question $it", SendStatus.Sent) },
    )

    @Test
    fun `the newest message stays in view when the keyboard takes room from below`() =
        runAndroidComposeUiTest<ComponentActivity> {
            setContent { PokeTheme { ChatScreen(thirtyQuestions, onAction = {}) } }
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
            PokeTheme { Box(Modifier.height(height)) { ChatScreen(thirtyQuestions, onAction = {}) } }
        }
        val before = onNodeWithText("question 25").getUnclippedBoundsInRoot()

        height = 700.dp

        assertEquals(before, onNodeWithText("question 25").getUnclippedBoundsInRoot())
    }

    private val pikachu = ChatPokemon(
        PokemonSummary(25, "pikachu", "", ""),
        listOf(PokemonType.ELECTRIC),
    )

    private fun answerWith(vararg bubbles: ChatBubble, reveal: Reveal? = null) = ChatSamples.greetingOnly.copy(
        items = listOf(ChatItem.User(1, "q", SendStatus.Sent), ChatItem.Bot(2, bubbles.toList(), emptyList())),
        reveal = reveal,
    )

    @Test
    fun `a tap on a Pokemon in a bubble asks to open it`() = runComposeUiTest {
        val actions = mutableListOf<ChatUiAction>()
        setContent {
            PokeTheme { ChatScreen(answerWith(ChatBubble.PokemonCard(pikachu)), onAction = { actions += it }) }
        }

        onNodeWithText("Pikachu").performClick()

        assertEquals(listOf<ChatUiAction>(ChatUiAction.OpenPokemon(25)), actions)
    }

    @Test
    fun `a bubble that has not appeared yet cannot be tapped`() = runComposeUiTest {
        val actions = mutableListOf<ChatUiAction>()
        val state = answerWith(
            ChatBubble.Text("one moment"),
            ChatBubble.PokemonCard(pikachu),
            reveal = Reveal(2, bubble = 0, letters = 1),
        )
        setContent { PokeTheme { ChatScreen(state, onAction = { actions += it }) } }

        onNodeWithText("Pikachu").performClick()

        assertEquals(emptyList<ChatUiAction>(), actions)
        // The whole text is there from the start, for TalkBack to read once.
        onNodeWithText("one moment").assertExists()
    }

    @Test
    fun `an answer keeps its height while it appears`() = runComposeUiTest {
        val long = ChatBubble.Text("a long answer ".repeat(30))
        var state by mutableStateOf(answerWith(long, ChatBubble.PokemonCard(pikachu), reveal = Reveal(2, 0, 0)))
        setContent { PokeTheme { ChatScreen(state, onAction = {}) } }
        val before = onNodeWithText("a long answer", substring = true).getUnclippedBoundsInRoot()

        state = state.copy(reveal = null)

        assertEquals(before, onNodeWithText("a long answer", substring = true).getUnclippedBoundsInRoot())
    }

    @Test
    fun `a comparison row is read with both names and a rich bubble as its text`() = runComposeUiTest {
        val side = ChatCompareSide(pikachu, listOf(PokemonStat(StatType.HP, 35)), 35, 4, 60)
        val compare = ChatBubble.Compare(side, side, "both are Pikachu")

        setContent { PokeTheme { ChatScreen(answerWith(compare), onAction = {}) } }

        onNodeWithContentDescription("both are Pikachu").assertExists()
        onNodeWithContentDescription("HP: Pikachu 35, Pikachu 35").assertExists()
        onNodeWithContentDescription("Height: Pikachu 0.4 m, Pikachu 0.4 m").assertExists()
    }

    @Test
    fun `a failed intro can be retried and back works while loading`() = runComposeUiTest {
        var state by mutableStateOf(ChatSamples.loading)
        setContent { PokeTheme { ChatScreen(state, onAction = { actions += it }) } }
        onNodeWithContentDescription(string(R.string.designsystem_back)).performClick()

        state = ChatSamples.error
        onNodeWithText(string(R.string.ui_retry)).performClick()

        assertEquals(listOf(ChatUiAction.Back, ChatUiAction.ReloadIntro), actions)
    }
}
