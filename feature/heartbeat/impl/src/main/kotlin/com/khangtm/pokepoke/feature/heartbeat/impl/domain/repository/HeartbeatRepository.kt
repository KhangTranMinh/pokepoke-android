package com.khangtm.pokepoke.feature.heartbeat.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.heartbeat.api.HeartbeatDeviceInfo
import com.khangtm.pokepoke.feature.heartbeat.impl.domain.model.HeartbeatRecord

/** Owns the record of the last successful heartbeat and the `POST v1/heartbeat` call. */
internal interface HeartbeatRepository {
    /** `null` while nothing was sent yet (or the stored record is incomplete). */
    suspend fun getLastSent(): DataResult<HeartbeatRecord?>

    /** Sends [info] with the installation id (`InstallationIdProvider`). Does not touch the record. */
    suspend fun send(info: HeartbeatDeviceInfo): DataResult<Unit>

    suspend fun saveLastSent(record: HeartbeatRecord): DataResult<Unit>
}
