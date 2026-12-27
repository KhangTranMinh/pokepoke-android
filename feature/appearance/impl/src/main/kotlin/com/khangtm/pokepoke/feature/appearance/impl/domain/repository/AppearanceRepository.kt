package com.khangtm.pokepoke.feature.appearance.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.AppearanceChange
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.AppearanceDetails
import com.khangtm.pokepoke.feature.appearance.impl.domain.model.SaveOutcome
import kotlinx.coroutines.flow.Flow

internal interface AppearanceRepository {
    /** The saved copy of [userId]. */
    fun observe(userId: String): Flow<DataResult<AppearanceDetails?>>

    /** [currentUserId] is asked again before saving: an answer for somebody else is dropped. */
    suspend fun refresh(userId: String, currentUserId: suspend () -> String?): DataResult<Unit>

    suspend fun save(
        userId: String,
        change: AppearanceChange,
        currentUserId: suspend () -> String?,
    ): DataResult<SaveOutcome>

    suspend fun clear(): DataResult<Unit>
}
