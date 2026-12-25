package com.khangtm.pokepoke.feature.analytics.api

import com.khangtm.pokepoke.core.common.DataResult

/**
 * Value of the `X-Session-Id` header: the id of the current usage session, or null while the user has sharing off.
 * It never waits for the network, so an OkHttp interceptor may block on it.
 */
fun interface UsageSessionIdProvider {
    suspend fun get(): DataResult<String?>
}
