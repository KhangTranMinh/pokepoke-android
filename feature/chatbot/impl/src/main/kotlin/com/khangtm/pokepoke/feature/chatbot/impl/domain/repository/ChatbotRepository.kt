package com.khangtm.pokepoke.feature.chatbot.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotIntro
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotReply

internal interface ChatbotRepository {
    suspend fun getIntro(): DataResult<ChatbotIntro>

    /** [messageId] is the id of this question: sending it again never charges twice. */
    suspend fun send(messageId: String, text: String, context: String): DataResult<ChatbotReply>
}
