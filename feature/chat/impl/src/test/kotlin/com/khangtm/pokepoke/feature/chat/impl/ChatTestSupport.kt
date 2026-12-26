package com.khangtm.pokepoke.feature.chat.impl

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.FakeAuthSession
import com.khangtm.pokepoke.feature.auth.api.Session
import com.khangtm.pokepoke.feature.credit.api.UpdateCreditBalanceUseCase
import com.khangtm.pokepoke.feature.chat.impl.domain.SenderBalanceSaver
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatAction
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatBubble
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatIntro
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatReply
import com.khangtm.pokepoke.feature.chat.impl.domain.repository.ChatRepository

internal val intro = ChatIntro(listOf(ChatBubble.Text("hello")), listOf("type?", "stats?"), creditCost = 1, creditBalance = 20)

internal fun reply(
    text: String = "answer",
    context: String = "ctx",
    balance: Int = 19,
    suggestions: List<String> = listOf("more?"),
    actions: List<ChatAction> = emptyList(),
) = ChatReply(listOf(ChatBubble.Text(text)), suggestions, actions, context, balance)

internal fun FakeAuthSession.signIn(userId: String) {
    state.value = AppResult.Success(AuthState.LoggedIn(Session(userId, "ash@example.com", "Ash", 0L)))
}

/** A repository that answers at once, a signed-in user and the balances that get saved. */
internal class FakeChat {
    private val auth = FakeAuthSession().apply { signIn("u1") }
    val saved = mutableListOf<Int>()
    val sent = mutableListOf<Triple<String, String, String>>()
    var introResult: DataResult<ChatIntro> = DataResult.Success(intro)
    var reply: DataResult<ChatReply> = DataResult.Success(reply())
    var whileRequesting: () -> Unit = {}

    val repository = object : ChatRepository {
        override suspend fun getIntro(): DataResult<ChatIntro> {
            whileRequesting()
            return introResult
        }

        override suspend fun send(messageId: String, text: String, context: String): DataResult<ChatReply> {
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
