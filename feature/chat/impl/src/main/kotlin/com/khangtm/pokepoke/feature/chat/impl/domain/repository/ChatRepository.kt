package com.khangtm.pokepoke.feature.chat.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatIntro
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatReply

internal interface ChatRepository {
    suspend fun getIntro(): DataResult<ChatIntro>

    /** [messageId] is the id of this question: sending it again never charges twice. */
    suspend fun send(messageId: String, text: String, context: String): DataResult<ChatReply>
}
