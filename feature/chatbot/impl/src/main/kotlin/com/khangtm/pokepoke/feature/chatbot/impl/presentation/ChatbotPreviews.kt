package com.khangtm.pokepoke.feature.chatbot.impl.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotAction
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotBubble
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme

/** Sample states, for the previews and the screenshot tests. */
internal object ChatbotSamples {
    private val suggestions = listOf("Pikachu hệ gì?", "So sánh Pikachu và Raichu", "Pokémon hệ lửa")
    private val greeting = ChatbotItem.Bot(
        1,
        listOf(ChatbotBubble.Text("Chào bạn! Mình là trợ lý Pokémon.")),
        suggestions,
    )
    private val question = ChatbotItem.User(2, "Pikachu tiến hóa thành gì", SendStatus.Sent)
    private val answer = ChatbotItem.Bot(
        3,
        listOf(
            ChatbotBubble.Text("Chuỗi tiến hóa của Pikachu:"),
            ChatbotBubble.Unknown("Pichu → Pikachu → Raichu"),
        ),
        listOf("Chỉ số Pikachu", "So sánh Pikachu và Raichu"),
    )

    private fun ready(vararg items: ChatbotItem, draft: String = "", balance: Int? = 19) = ChatbotUiState(
        intro = IntroState.Ready,
        items = items.toList(),
        draft = draft,
        creditCost = 1,
        balance = balance,
        availableActions = setOf(ChatbotAction.OPEN_QUIZ),
    )

    fun answerOf(bubble: ChatbotBubble) = ready(greeting, question, ChatbotItem.Bot(3, listOf(bubble), emptyList()))

    val greetingOnly = ready(greeting, balance = 20)
    val conversation = ready(greeting, question, answer)
    val sending = ready(greeting, question.copy(status = SendStatus.Sending))
    val failed = ready(greeting, question.copy(status = SendStatus.Failed(AppError.NoConnection)))
    val outOfCredit = ready(
        greeting,
        question,
        ChatbotItem.Bot(3, listOf(ChatbotBubble.Text("Bạn đã hết credit")), emptyList(), listOf(ChatbotAction.OPEN_QUIZ)),
        balance = 0,
    )
    val tooLong = ready(greeting, draft = "Pikachu tiến hóa thành gì vậy bạn? ".repeat(7))
    val loading = ChatbotUiState()
    val error = ChatbotUiState(intro = IntroState.Error(AppError.NoConnection))
}

@Composable
private fun Sample(state: ChatbotUiState, dark: Boolean = false) {
    PokeTheme(dark) { ChatbotScreen(state, onAction = {}) }
}

@Preview
@Composable
private fun ConversationPreview() = Sample(ChatbotSamples.conversation)

@Preview
@Composable
private fun SendingDarkPreview() = Sample(ChatbotSamples.sending, dark = true)

@Preview(locale = "vi")
@Composable
private fun FailedPreview() = Sample(ChatbotSamples.failed)

@Preview(fontScale = 2f)
@Composable
private fun OutOfCreditLargeTextPreview() = Sample(ChatbotSamples.outOfCredit)

@Preview
@Composable
private fun TooLongDarkPreview() = Sample(ChatbotSamples.tooLong, dark = true)

@Preview
@Composable
private fun ErrorPreview() = Sample(ChatbotSamples.error)

@Preview
@Composable
private fun CompareBubblePreview() = Sample(ChatbotSamples.answerOf(BubbleSamples.compare))

@Preview(locale = "vi")
@Composable
private fun EvolutionBubblePreview() = Sample(ChatbotSamples.answerOf(BubbleSamples.evolution))

@Preview(fontScale = 2f)
@Composable
private fun StatsBubblePreview() = Sample(ChatbotSamples.answerOf(BubbleSamples.stats), dark = true)

@Preview
@Composable
private fun ListBubblePreview() = Sample(ChatbotSamples.answerOf(BubbleSamples.list))
