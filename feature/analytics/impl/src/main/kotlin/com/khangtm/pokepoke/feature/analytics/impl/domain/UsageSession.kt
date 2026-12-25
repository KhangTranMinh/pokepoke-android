package com.khangtm.pokepoke.feature.analytics.impl.domain

import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Id of the current usage session, in memory only (a new process is a new session). Apart from [UsageRecorder], which
 * renews it, so that the header provider needs nothing that needs the HTTP client.
 */
@Singleton
internal class UsageSession @Inject constructor() {
    private var current: String? = null

    @Synchronized
    fun id(): String = current ?: UUID.randomUUID().toString().also { current = it }

    @Synchronized
    fun renew() {
        current = UUID.randomUUID().toString()
    }
}
