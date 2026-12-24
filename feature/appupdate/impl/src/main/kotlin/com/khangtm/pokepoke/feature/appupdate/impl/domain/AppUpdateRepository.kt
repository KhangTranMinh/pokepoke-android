package com.khangtm.pokepoke.feature.appupdate.impl.domain

import com.khangtm.pokepoke.core.common.DataResult
import kotlinx.coroutines.flow.Flow

/** `GET v1/app-config` as the server sent it; versions are not validated here. */
internal data class AppConfig(val minVersion: String?, val latestVersion: String?, val updateUrl: String?)

/** The server answered a request with `426 update_required`. */
internal data class UpdateRejection(val minVersion: String?, val updateUrl: String?)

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
