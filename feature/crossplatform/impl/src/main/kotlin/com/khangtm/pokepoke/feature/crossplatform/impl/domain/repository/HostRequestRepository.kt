package com.khangtm.pokepoke.feature.crossplatform.impl.domain.repository

import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.model.HostAnswer

internal interface HostRequestRepository {
    /** [path] is relative to the base URL and already checked. Cancelling the caller cancels the HTTP call. */
    suspend fun send(method: String, path: String, body: String?): DataResult<HostAnswer>
}
