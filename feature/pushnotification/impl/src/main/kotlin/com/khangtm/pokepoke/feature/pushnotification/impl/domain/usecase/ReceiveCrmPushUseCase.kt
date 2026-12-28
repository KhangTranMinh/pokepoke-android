package com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.map
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.repository.CrmPushHistoryRepository
import javax.inject.Inject

/** Whether to show the CRM push [messageId]: the user to show it to, or null when signed out or already shown. */
internal fun interface ReceiveCrmPushUseCase {
    suspend operator fun invoke(messageId: String): AppResult<String?>
}

internal class ReceiveCrmPushUseCaseImpl @Inject constructor(
    private val history: CrmPushHistoryRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
) : ReceiveCrmPushUseCase {
    override suspend fun invoke(messageId: String): AppResult<String?> {
        val userId = observeAuthState.currentUserId() ?: return AppResult.Success(null)
        return history.markReceived(messageId).map { isNew -> userId.takeIf { isNew } }.toAppResult()
    }
}
