package com.khangtm.pokepoke.feature.chat.impl.data.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.feature.chat.impl.data.remote.ChatApi
import com.khangtm.pokepoke.feature.chat.impl.data.remote.ChatMessageBody
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatAction
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatIntro
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatReply
import com.khangtm.pokepoke.feature.chat.impl.domain.repository.ChatRepository
import javax.inject.Inject

internal class ChatRepositoryImpl @Inject constructor(
    private val api: ChatApi,
    private val errorCodeParser: HttpErrorCodeParser,
) : ChatRepository {

    override suspend fun getIntro(): DataResult<ChatIntro> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            val dto = api.intro()
            ChatIntro(
                bubbles = dto.bubbles.mapNotNull { it.toChatBubble() },
                suggestions = dto.suggestions,
                creditCost = dto.creditCost,
                creditBalance = dto.creditBalance,
            )
        }

    override suspend fun send(messageId: String, text: String, context: String): DataResult<ChatReply> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            val dto = api.send(ChatMessageBody(messageId, text, context))
            ChatReply(
                bubbles = dto.bubbles.mapNotNull { it.toChatBubble() },
                suggestions = dto.suggestions,
                actions = dto.actions.mapNotNull { it.toAction() },
                context = dto.context,
                creditBalance = dto.creditBalance,
            )
        }

    /** An action this version does not know has no button. */
    private fun String.toAction(): ChatAction? = when (this) {
        "open_quiz" -> ChatAction.OPEN_QUIZ
        "open_topup" -> ChatAction.OPEN_TOPUP
        else -> null
    }
}
