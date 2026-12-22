package com.khangtm.pokepoke.feature.heartbeat.impl.domain

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.heartbeat.api.HeartbeatDeviceInfo

/** The last successful heartbeat: when, and the [signature] (user, language, notification setting) it reported. */
internal data class HeartbeatRecord(val sentAtMillis: Long, val signature: String)

/** Owns the `installationId`, the record of the last successful heartbeat and the `POST v1/heartbeat` call. */
internal interface HeartbeatRepository {
    /** `null` while nothing was sent yet (or the stored record is incomplete). */
    suspend fun getLastSent(): DataResult<HeartbeatRecord?>

    /** Sends [info] with the installation id (created and stored on first use). Does not touch the record. */
    suspend fun send(info: HeartbeatDeviceInfo): DataResult<Unit>

    suspend fun saveLastSent(record: HeartbeatRecord): DataResult<Unit>
}
