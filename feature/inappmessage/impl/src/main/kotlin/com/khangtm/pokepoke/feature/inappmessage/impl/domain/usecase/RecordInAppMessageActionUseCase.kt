package com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.model.InAppMessageAction
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository.InAppMessageRepository
import javax.inject.Inject

/** Saves what happened to a message of [userId], then sends what that user has waiting. */
internal fun interface RecordInAppMessageActionUseCase {
    suspend operator fun invoke(userId: String, messageId: String, action: InAppMessageAction): AppResult<Unit>
}

internal class RecordInAppMessageActionUseCaseImpl @Inject constructor(
    private val repository: InAppMessageRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
) : RecordInAppMessageActionUseCase {
    override suspend fun invoke(userId: String, messageId: String, action: InAppMessageAction): AppResult<Unit> {
        val saved = repository.record(userId, messageId, action)
        if (saved is DataResult.Failure) return saved.toAppResult()
        return repository.flush(userId) { observeAuthState.currentUserId() }.toAppResult()
    }
}
