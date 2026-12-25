package com.khangtm.pokepoke.feature.analytics.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import kotlinx.coroutines.flow.Flow

/** The "share usage data" switch of the Me tab. */
internal interface SharingRepository {
    fun observeEnabled(): Flow<DataResult<Boolean>>

    suspend fun isEnabled(): DataResult<Boolean>

    suspend fun setEnabled(enabled: Boolean): DataResult<Unit>
}
