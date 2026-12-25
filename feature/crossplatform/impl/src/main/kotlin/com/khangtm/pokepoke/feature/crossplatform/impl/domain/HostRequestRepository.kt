package com.khangtm.pokepoke.feature.crossplatform.impl.domain

import com.khangtm.pokepoke.core.common.DataResult

/** What the server said, whatever the status: an HTTP error is an answer, not a failure. */
internal data class HostAnswer(val status: Int, val body: String?)

internal interface HostRequestRepository {
    /** [path] is relative to the base URL and already checked. Cancelling the caller cancels the HTTP call. */
    suspend fun send(method: String, path: String, body: String?): DataResult<HostAnswer>
}
