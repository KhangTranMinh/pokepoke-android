package com.khangtm.pokepoke.feature.featureflag.impl.domain

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import kotlinx.coroutines.flow.Flow

/** The last load of this process that succeeded: for which user ([userId] null = signed out) and when. */
internal data class FeatureRefresh(val userId: String?, val atMillis: Long)

/** Owns the saved flags, the flags forced by the debug tool, `GET v1/features` and the pending "paused" notice. */
internal interface FeatureFlagRepository {
    /** The server value saved on this device, `null` when there is none. */
    fun observeSaved(feature: AppFeature): Flow<DataResult<Boolean?>>

    /** The value forced on this device by the debug tool, `null` when not forced. */
    fun observeOverride(feature: AppFeature): Flow<DataResult<Boolean?>>

    /**
     * Loads and saves the flags for [userId] (the request itself is authorised by the session). Callers asking for the
     * same user while a load runs share it; cancelling a caller does not cancel the load. An answer that arrives after a
     * newer load was started, or after [disable], is dropped.
     */
    suspend fun refresh(userId: String?): DataResult<Unit>

    suspend fun getLastRefresh(): DataResult<FeatureRefresh?>

    /**
     * Whether the newest load of this process that finished, successfully or not, was for [userId]. A dropped load does
     * not count.
     */
    suspend fun hasFinishedLoad(userId: String): DataResult<Boolean>

    /** Saves [feature] as off (null: a feature this version does not know) and drops the loads that are running. */
    suspend fun disable(feature: AppFeature?): DataResult<Unit>

    fun observePausedNotice(): Flow<DataResult<Boolean>>

    suspend fun setPausedNotice(pending: Boolean): DataResult<Unit>
}
