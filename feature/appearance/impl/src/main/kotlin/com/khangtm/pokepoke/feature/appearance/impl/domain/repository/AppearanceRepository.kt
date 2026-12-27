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
    /**
     * Callers that overlap share one request. [afterChange]: something just changed on the server, so a request asked
     * before this call is not an answer.
     */
    suspend fun refresh(
        userId: String,
        afterChange: Boolean = false,
        currentUserId: suspend () -> String?,
    ): DataResult<Unit>

    suspend fun save(
        userId: String,
        change: AppearanceChange,
        currentUserId: suspend () -> String?,
    ): DataResult<SaveOutcome>

    suspend fun clear(): DataResult<Unit>
}
