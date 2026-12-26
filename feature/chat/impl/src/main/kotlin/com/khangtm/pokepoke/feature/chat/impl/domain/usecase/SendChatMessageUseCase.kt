package com.khangtm.pokepoke.feature.chat.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.chat.impl.domain.SenderBalanceSaver
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatReply
import com.khangtm.pokepoke.feature.chat.impl.domain.repository.ChatRepository
import javax.inject.Inject

/** Sends one question and saves the balance of the answer. A retry passes the same [messageId] again. */
internal fun interface SendChatMessageUseCase {
    suspend operator fun invoke(messageId: String, text: String, context: String): AppResult<ChatReply>
}

internal class SendChatMessageUseCaseImpl @Inject constructor(
    private val repository: ChatRepository,
    private val balanceSaver: SenderBalanceSaver,
) : SendChatMessageUseCase {
    override suspend fun invoke(messageId: String, text: String, context: String): AppResult<ChatReply> =
        balanceSaver.saving(ChatReply::creditBalance) { repository.send(messageId, text, context) }
}
