package com.khangtm.pokepoke.feature.pushnotification.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import kotlinx.coroutines.flow.Flow

/** Owns the "the notification permission was asked once" flag (docs/design/contracts.md §9). */
internal interface PushNotificationPermissionRepository {
    /** Emits `false` while the flag was never written. */
    fun observeAsked(): Flow<DataResult<Boolean>>

    suspend fun markAsked(): DataResult<Unit>
}
