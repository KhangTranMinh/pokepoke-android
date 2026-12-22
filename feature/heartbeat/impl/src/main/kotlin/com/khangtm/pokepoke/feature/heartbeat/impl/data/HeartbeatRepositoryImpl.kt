package com.khangtm.pokepoke.feature.heartbeat.impl.data

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.core.storage.api.KeyValueStoreFactory
import com.khangtm.pokepoke.feature.heartbeat.api.HeartbeatDeviceInfo
import com.khangtm.pokepoke.feature.heartbeat.impl.domain.HeartbeatRecord
import com.khangtm.pokepoke.feature.heartbeat.impl.domain.HeartbeatRepository
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class HeartbeatRepositoryImpl @Inject constructor(
    storeFactory: KeyValueStoreFactory,
    private val api: HeartbeatApi,
    private val errorCodeParser: HttpErrorCodeParser,
) : HeartbeatRepository {

    private val store = storeFactory.create(STORE_NAME)
    private val idLock = Mutex()

    override suspend fun getLastSent(): DataResult<HeartbeatRecord?> =
        dataResultOf({ DataError.Local.Read(it) }) {
            val at = store.observeLong(KEY_LAST_SENT_AT).first()
            val signature = store.observeString(KEY_LAST_SENT_SIGNATURE).first()
            if (at != null && signature != null) HeartbeatRecord(at, signature) else null
        }

    override suspend fun send(info: HeartbeatDeviceInfo): DataResult<Unit> =
        when (val id = installationId()) {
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

    /** A random UUID v4 made once and kept; a reinstall starts a new one (no hardware id is used). */
    private suspend fun installationId(): DataResult<String> =
        dataResultOf({ DataError.Local.Read(it) }) {
            idLock.withLock {
                store.observeString(KEY_INSTALLATION_ID).first()
                    ?: UUID.randomUUID().toString().also { store.putString(KEY_INSTALLATION_ID, it) }
            }
        }

    internal companion object {
        const val STORE_NAME = "heartbeat"
        const val KEY_INSTALLATION_ID = "installation_id"
        const val KEY_LAST_SENT_AT = "last_sent_at"
        const val KEY_LAST_SENT_SIGNATURE = "last_sent_signature"
        const val PLATFORM = "android"
    }
}
