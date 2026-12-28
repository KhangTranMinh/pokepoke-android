package com.khangtm.pokepoke.feature.chatbot.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.chatbot.impl.domain.SenderBalanceSaver
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotReply
import com.khangtm.pokepoke.feature.chatbot.impl.domain.repository.ChatbotRepository
import javax.inject.Inject

/** Sends one question and saves the balance of the answer. A retry passes the same [messageId] again. */
internal fun interface SendChatbotMessageUseCase {
    suspend operator fun invoke(messageId: String, text: String, context: String): AppResult<ChatbotReply>
}

internal class SendChatbotMessageUseCaseImpl @Inject constructor(
    private val repository: ChatbotRepository,
    private val balanceSaver: SenderBalanceSaver,
) : SendChatbotMessageUseCase {
    override suspend fun invoke(messageId: String, text: String, context: String): AppResult<ChatbotReply> =
        balanceSaver.saving(ChatbotReply::creditBalance) { repository.send(messageId, text, context) }
}
