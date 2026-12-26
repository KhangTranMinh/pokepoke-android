package com.khangtm.pokepoke.feature.chat.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.chat.impl.domain.SenderBalanceSaver
import com.khangtm.pokepoke.feature.chat.impl.domain.model.ChatIntro
import com.khangtm.pokepoke.feature.chat.impl.domain.repository.ChatRepository
import javax.inject.Inject

/** The greeting and the first suggestions; saves the balance that comes with them. */
internal fun interface GetChatIntroUseCase {
    suspend operator fun invoke(): AppResult<ChatIntro>
}

internal class GetChatIntroUseCaseImpl @Inject constructor(
    private val repository: ChatRepository,
    private val balanceSaver: SenderBalanceSaver,
) : GetChatIntroUseCase {
    override suspend fun invoke(): AppResult<ChatIntro> =
        balanceSaver.saving(ChatIntro::creditBalance) { repository.getIntro() }
}
