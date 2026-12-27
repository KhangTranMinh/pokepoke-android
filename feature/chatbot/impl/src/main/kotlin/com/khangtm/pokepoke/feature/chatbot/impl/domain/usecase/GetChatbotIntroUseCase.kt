package com.khangtm.pokepoke.feature.chatbot.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.chatbot.impl.domain.SenderBalanceSaver
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotIntro
import com.khangtm.pokepoke.feature.chatbot.impl.domain.repository.ChatbotRepository
import javax.inject.Inject

/** The greeting and the first suggestions; saves the balance that comes with them. */
internal fun interface GetChatbotIntroUseCase {
    suspend operator fun invoke(): AppResult<ChatbotIntro>
}

internal class GetChatbotIntroUseCaseImpl @Inject constructor(
    private val repository: ChatbotRepository,
    private val balanceSaver: SenderBalanceSaver,
) : GetChatbotIntroUseCase {
    override suspend fun invoke(): AppResult<ChatbotIntro> =
        balanceSaver.saving(ChatbotIntro::creditBalance) { repository.getIntro() }
}
