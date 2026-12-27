package com.khangtm.pokepoke.feature.chatbot.impl

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.credit.api.UpdateCreditBalanceUseCase
import com.khangtm.pokepoke.feature.chatbot.impl.domain.SenderBalanceSaver
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotAction
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotBubble
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotIntro
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotReply
import com.khangtm.pokepoke.feature.chatbot.impl.domain.repository.ChatbotRepository

internal val intro = ChatbotIntro(listOf(ChatbotBubble.Text("hello")), listOf("type?", "stats?"), creditCost = 1, creditBalance = 20)

internal fun reply(
    text: String = "answer",
    context: String = "ctx",
    balance: Int = 19,
    suggestions: List<String> = listOf("more?"),
    actions: List<ChatbotAction> = emptyList(),
) = ChatbotReply(listOf(ChatbotBubble.Text(text)), suggestions, actions, context, balance)

internal fun FakeAuthSession.signIn(userId: String) {
    state.value = AppResult.Success(AuthState.LoggedIn(Session(userId, "ash@example.com", "Ash", 0L)))
}

/** A repository that answers at once, a signed-in user and the balances that get saved. */
internal class FakeChatbot {
    private val auth = FakeAuthSession().apply { signIn("u1") }
    val saved = mutableListOf<Int>()
    val sent = mutableListOf<Triple<String, String, String>>()
    var introResult: DataResult<ChatbotIntro> = DataResult.Success(intro)
    var reply: DataResult<ChatbotReply> = DataResult.Success(reply())
    var whileRequesting: () -> Unit = {}

    val repository = object : ChatbotRepository {
        override suspend fun getIntro(): DataResult<ChatbotIntro> {
            whileRequesting()
            return introResult
        }

        override suspend fun send(messageId: String, text: String, context: String): DataResult<ChatbotReply> {
            sent += Triple(messageId, text, context)
            whileRequesting()
            return reply
        }
    }

    val balanceSaver = SenderBalanceSaver(
        auth.observeAuthState,
        UpdateCreditBalanceUseCase {
            saved += it
            AppResult.Success(Unit)
        },
    )

    fun signIn(userId: String) = auth.signIn(userId)

    fun signOut() {
        auth.state.value = AppResult.Success(AuthState.LoggedOut)
    }
}
