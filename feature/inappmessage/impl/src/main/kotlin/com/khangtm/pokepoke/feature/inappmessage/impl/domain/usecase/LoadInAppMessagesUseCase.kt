package com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.map
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessage
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository.InAppMessageRepository
import com.khangtm.pokepoke.core.common.Clock
import javax.inject.Inject

/**
 * The messages of the signed-in user that may still be shown. What is waiting to be sent goes first, so the server does
 * not give back a message that was already shown; those shown here are left out in any case.
 */
internal fun interface LoadInAppMessagesUseCase {
    suspend operator fun invoke(): AppResult<List<InAppMessage>>
}

internal class LoadInAppMessagesUseCaseImpl @Inject constructor(
    private val repository: InAppMessageRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
    private val clock: Clock,
) : LoadInAppMessagesUseCase {
    override suspend fun invoke(): AppResult<List<InAppMessage>> {
        val userId = observeAuthState.currentUserId() ?: return AppResult.Success(emptyList())
        // A failure here only means it is sent later.
        repository.flush(userId) { observeAuthState.currentUserId() }
        val messages = repository.getMessages()
        val shown = repository.getShownIds(userId)
        return when {
            messages !is DataResult.Success -> messages.toAppResult()
            // Without the history nothing is shown: a message could come back.
            shown !is DataResult.Success -> shown.map { emptyList<InAppMessage>() }.toAppResult()
            observeAuthState.currentUserId() != userId -> AppResult.Success(emptyList())
            else -> AppResult.Success(
                messages.value.filter { it.id !in shown.value && it.expiresAt.toEpochMilli() > clock.nowMillis() },
            )
        }
    }
}
