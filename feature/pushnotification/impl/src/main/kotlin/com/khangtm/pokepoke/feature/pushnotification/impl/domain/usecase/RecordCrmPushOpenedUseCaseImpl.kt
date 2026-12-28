package com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.analytics.api.AnalyticsEvent
import com.khangtm.pokepoke.feature.analytics.api.TrackEventUseCase
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.pushnotification.api.RecordCrmPushOpenedUseCase
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.repository.CrmPushHistoryRepository
import javax.inject.Inject

internal class RecordCrmPushOpenedUseCaseImpl @Inject constructor(
    private val history: CrmPushHistoryRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
    private val trackEvent: TrackEventUseCase,
) : RecordCrmPushOpenedUseCase {
    override suspend fun invoke(messageId: String, recipientUserId: String): AppResult<Unit> {
        if (observeAuthState.currentUserId() != recipientUserId) return AppResult.Success(Unit)
        // Without the history it is not known whether this tap was counted: better once less.
        if (history.markOpened(messageId) != DataResult.Success(true)) return AppResult.Success(Unit)
        return trackEvent(AnalyticsEvent("push_opened", mapOf("messageId" to messageId)))
    }
}
