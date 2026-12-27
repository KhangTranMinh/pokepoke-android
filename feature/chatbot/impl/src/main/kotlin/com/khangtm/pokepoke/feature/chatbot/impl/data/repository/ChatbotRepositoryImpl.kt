package com.khangtm.pokepoke.feature.chatbot.impl.data.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.feature.chatbot.impl.data.remote.ChatbotApi
import com.khangtm.pokepoke.feature.chatbot.impl.data.remote.ChatbotMessageBody
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotAction
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotIntro
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotReply
import com.khangtm.pokepoke.feature.chatbot.impl.domain.repository.ChatbotRepository
import javax.inject.Inject

internal class ChatbotRepositoryImpl @Inject constructor(
    private val api: ChatbotApi,
    private val errorCodeParser: HttpErrorCodeParser,
) : ChatbotRepository {

    override suspend fun getIntro(): DataResult<ChatbotIntro> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            val dto = api.intro()
            ChatbotIntro(
                bubbles = dto.bubbles.mapNotNull { it.toChatbotBubble() },
                suggestions = dto.suggestions,
                creditCost = dto.creditCost,
                creditBalance = dto.creditBalance,
            )
        }

    override suspend fun send(messageId: String, text: String, context: String): DataResult<ChatbotReply> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            val dto = api.send(ChatbotMessageBody(messageId, text, context))
            ChatbotReply(
                bubbles = dto.bubbles.mapNotNull { it.toChatbotBubble() },
                suggestions = dto.suggestions,
                actions = dto.actions.mapNotNull { it.toAction() },
                context = dto.context,
                creditBalance = dto.creditBalance,
            )
        }

    /** An action this version does not know has no button. */
    private fun String.toAction(): ChatbotAction? = when (this) {
        "open_quiz" -> ChatbotAction.OPEN_QUIZ
        "open_topup" -> ChatbotAction.OPEN_TOPUP
        else -> null
    }
}
