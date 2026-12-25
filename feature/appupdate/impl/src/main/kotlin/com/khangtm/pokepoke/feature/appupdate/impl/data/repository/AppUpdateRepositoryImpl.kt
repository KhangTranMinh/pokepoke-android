package com.khangtm.pokepoke.feature.appupdate.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.asDataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.core.storage.api.KeyValueStoreFactory
import com.khangtm.pokepoke.feature.appupdate.impl.data.local.AppUpdateMemory
import com.khangtm.pokepoke.feature.appupdate.impl.data.remote.AppConfigApi
import com.khangtm.pokepoke.feature.appupdate.impl.domain.model.AppConfig
import com.khangtm.pokepoke.feature.appupdate.impl.domain.model.UpdateRejection
import com.khangtm.pokepoke.feature.appupdate.impl.domain.repository.AppUpdateRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class AppUpdateRepositoryImpl @Inject constructor(
    storeFactory: KeyValueStoreFactory,
    private val api: AppConfigApi,
    private val memory: AppUpdateMemory,
    private val errorCodeParser: HttpErrorCodeParser,
) : AppUpdateRepository {

    private val store = storeFactory.create(STORE_NAME)

    override suspend fun refreshConfig(): DataResult<Unit> =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            val dto = api.get(PLATFORM)
            memory.config.value = AppConfig(dto.minVersion, dto.latestVersion, dto.updateUrl)
        }

    override fun observeConfig(): Flow<DataResult<AppConfig?>> =
        memory.config.asDataResult { DataError.Local.Read(it) }

    override fun observeRejection(): Flow<DataResult<UpdateRejection?>> =
        memory.rejection.asDataResult { DataError.Local.Read(it) }

    override fun observeDismissedVersion(): Flow<DataResult<String?>> =
        store.observeString(KEY_DISMISSED_VERSION).asDataResult { DataError.Local.Read(it) }

    override suspend fun dismissVersion(version: String): DataResult<Unit> =
        dataResultOf({ DataError.Local.Write(it) }) { store.putString(KEY_DISMISSED_VERSION, version) }

    internal companion object {
        const val STORE_NAME = "app_update"
        const val KEY_DISMISSED_VERSION = "dismissed_version"
        const val PLATFORM = "android"
    }
}
