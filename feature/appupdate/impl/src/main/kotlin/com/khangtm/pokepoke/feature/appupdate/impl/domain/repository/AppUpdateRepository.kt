package com.khangtm.pokepoke.feature.appupdate.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.appupdate.impl.domain.model.AppConfig
import com.khangtm.pokepoke.feature.appupdate.impl.domain.model.UpdateRejection
import kotlinx.coroutines.flow.Flow

/** What the backend says about app versions (kept for the life of the process) and what the user dismissed. */
internal interface AppUpdateRepository {
    /** Fetches the configuration; on success [observeConfig] emits it. */
    suspend fun refreshConfig(): DataResult<Unit>

    fun observeConfig(): Flow<DataResult<AppConfig?>>

    /** Null until a request was answered `426 update_required`; never goes back to null. */
    fun observeRejection(): Flow<DataResult<UpdateRejection?>>

    /** The `latestVersion` whose "update available" banner was dismissed. */
    fun observeDismissedVersion(): Flow<DataResult<String?>>

    suspend fun dismissVersion(version: String): DataResult<Unit>
}
