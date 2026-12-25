package com.khangtm.pokepoke.feature.heartbeat.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.core.storage.api.KeyValueStoreFactory
import com.khangtm.pokepoke.feature.heartbeat.api.HeartbeatDeviceInfo
import com.khangtm.pokepoke.feature.heartbeat.api.InstallationIdProvider
import com.khangtm.pokepoke.feature.heartbeat.impl.data.remote.HeartbeatApi
import com.khangtm.pokepoke.feature.heartbeat.impl.data.remote.HeartbeatRequestDto
import com.khangtm.pokepoke.feature.heartbeat.impl.domain.model.HeartbeatRecord
import com.khangtm.pokepoke.feature.heartbeat.impl.domain.repository.HeartbeatRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

internal class HeartbeatRepositoryImpl @Inject constructor(
    storeFactory: KeyValueStoreFactory,
    private val api: HeartbeatApi,
    private val errorCodeParser: HttpErrorCodeParser,
    private val installationIdProvider: InstallationIdProvider,
) : HeartbeatRepository {

    private val store = storeFactory.create(STORE_NAME)

    override suspend fun getLastSent(): DataResult<HeartbeatRecord?> =
        dataResultOf({ DataError.Local.Read(it) }) {
            val at = store.observeLong(KEY_LAST_SENT_AT).first()
            val signature = store.observeString(KEY_LAST_SENT_SIGNATURE).first()
            if (at != null && signature != null) HeartbeatRecord(at, signature) else null
        }

    override suspend fun send(info: HeartbeatDeviceInfo): DataResult<Unit> =
        when (val id = installationIdProvider.get()) {
            is DataResult.Failure -> id
            is DataResult.Success -> dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
                api.send(
                    HeartbeatRequestDto(
                        installationId = id.value,
                        platform = PLATFORM,
                        flavor = info.flavor,
                        appVersion = info.appVersion,
                        buildNumber = info.buildNumber,
                        osVersion = info.osVersion,
                        deviceModel = info.deviceModel,
                        locale = info.locale,
                        pushEnabled = info.pushEnabled,
                    ),
                )
            }
        }

    override suspend fun saveLastSent(record: HeartbeatRecord): DataResult<Unit> =
        dataResultOf({ DataError.Local.Write(it) }) {
            store.putString(KEY_LAST_SENT_SIGNATURE, record.signature)
            store.putLong(KEY_LAST_SENT_AT, record.sentAtMillis)
        }

    internal companion object {
        const val STORE_NAME = "heartbeat"
        const val KEY_LAST_SENT_AT = "last_sent_at"
        const val KEY_LAST_SENT_SIGNATURE = "last_sent_signature"
        const val PLATFORM = "android"
    }
}
