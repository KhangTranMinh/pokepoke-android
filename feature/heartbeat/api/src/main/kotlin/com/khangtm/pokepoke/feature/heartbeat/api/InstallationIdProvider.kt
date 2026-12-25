package com.khangtm.pokepoke.feature.heartbeat.api

import com.khangtm.pokepoke.core.common.DataResult

/**
 * The id of this installation: a random UUID made once and kept, sent by the heartbeat and as `X-Installation-Id`
 * (backend `docs/api.md` §11, §13). A reinstall starts a new one.
 */
fun interface InstallationIdProvider {
    /** Answered from memory after the first read. A storage error is a `Failure` and the next call reads again. */
    suspend fun get(): DataResult<String>
}
