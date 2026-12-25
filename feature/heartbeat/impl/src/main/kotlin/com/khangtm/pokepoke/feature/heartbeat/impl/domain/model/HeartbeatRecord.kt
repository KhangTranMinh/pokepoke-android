package com.khangtm.pokepoke.feature.heartbeat.impl.domain.model

/** The last successful heartbeat: when, and the [signature] (user, language, notification setting) it reported. */
internal data class HeartbeatRecord(val sentAtMillis: Long, val signature: String)
