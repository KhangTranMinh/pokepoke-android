package com.khangtm.pokepoke.feature.inapp.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.inapp.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.inapp.impl.domain.model.InAppAction
import com.khangtm.pokepoke.feature.inapp.impl.domain.repository.InAppRepository
import javax.inject.Inject

/** Saves what happened to a message of [userId], then sends what that user has waiting. */
internal fun interface RecordInAppActionUseCase {
    suspend operator fun invoke(userId: String, messageId: String, action: InAppAction): AppResult<Unit>
}

internal class RecordInAppActionUseCaseImpl @Inject constructor(
    private val repository: InAppRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
) : RecordInAppActionUseCase {
    override suspend fun invoke(userId: String, messageId: String, action: InAppAction): AppResult<Unit> {
        val saved = repository.record(userId, messageId, action)
        if (saved is DataResult.Failure) return saved.toAppResult()
        return repository.flush(userId) { observeAuthState.currentUserId() }.toAppResult()
    }
}
