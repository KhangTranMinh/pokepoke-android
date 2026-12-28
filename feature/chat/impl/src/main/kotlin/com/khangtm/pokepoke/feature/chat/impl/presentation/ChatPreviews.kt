package com.khangtm.pokepoke.feature.chat.impl.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatAction
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatBubble
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme

/** Sample states, for the previews and the screenshot tests. */
internal object ChatSamples {
    private val suggestions = listOf("Pikachu hệ gì?", "So sánh Pikachu và Raichu", "Pokémon hệ lửa")
    private val greeting = ChatItem.Bot(
        1,
        listOf(ChatBubble.Text("Chào bạn! Mình là trợ lý Pokémon.")),
        suggestions,
    )
    private val question = ChatItem.User(2, "Pikachu tiến hóa thành gì", SendStatus.Sent)
    private val answer = ChatItem.Bot(
        3,
        listOf(
            ChatBubble.Text("Chuỗi tiến hóa của Pikachu:"),
            ChatBubble.Unknown("Pichu → Pikachu → Raichu"),
        ),
        listOf("Chỉ số Pikachu", "So sánh Pikachu và Raichu"),
    )

    private fun ready(vararg items: ChatItem, draft: String = "", balance: Int? = 19) = ChatUiState(
        intro = IntroState.Ready,
        items = items.toList(),
        draft = draft,
        creditCost = 1,
        balance = balance,
        availableActions = setOf(ChatAction.OPEN_QUIZ),
    )

    fun answerOf(bubble: ChatBubble) = ready(greeting, question, ChatItem.Bot(3, listOf(bubble), emptyList()))

    val greetingOnly = ready(greeting, balance = 20)
    val conversation = ready(greeting, question, answer)
    val sending = ready(greeting, question.copy(status = SendStatus.Sending))
    val failed = ready(greeting, question.copy(status = SendStatus.Failed(AppError.NoConnection)))
    val outOfCredit = ready(
        greeting,
        question,
        ChatItem.Bot(3, listOf(ChatBubble.Text("Bạn đã hết credit")), emptyList(), listOf(ChatAction.OPEN_QUIZ)),
        balance = 0,
    )
    val tooLong = ready(greeting, draft = "Pikachu tiến hóa thành gì vậy bạn? ".repeat(7))
    val loading = ChatUiState()
    val error = ChatUiState(intro = IntroState.Error(AppError.NoConnection))
}

@Composable
private fun Sample(state: ChatUiState, dark: Boolean = false) {
    PokeTheme(dark) { ChatScreen(state, onAction = {}) }
}

@Preview
@Composable
private fun ConversationPreview() = Sample(ChatSamples.conversation)

@Preview
@Composable
private fun SendingDarkPreview() = Sample(ChatSamples.sending, dark = true)

@Preview(locale = "vi")
@Composable
private fun FailedPreview() = Sample(ChatSamples.failed)

@Preview(fontScale = 2f)
@Composable
private fun OutOfCreditLargeTextPreview() = Sample(ChatSamples.outOfCredit)

@Preview
@Composable
private fun TooLongDarkPreview() = Sample(ChatSamples.tooLong, dark = true)

@Preview
@Composable
private fun ErrorPreview() = Sample(ChatSamples.error)

@Preview
@Composable
private fun CompareBubblePreview() = Sample(ChatSamples.answerOf(BubbleSamples.compare))

@Preview(locale = "vi")
@Composable
private fun EvolutionBubblePreview() = Sample(ChatSamples.answerOf(BubbleSamples.evolution))

@Preview(fontScale = 2f)
@Composable
private fun StatsBubblePreview() = Sample(ChatSamples.answerOf(BubbleSamples.stats), dark = true)

@Preview
@Composable
private fun ListBubblePreview() = Sample(ChatSamples.answerOf(BubbleSamples.list))
