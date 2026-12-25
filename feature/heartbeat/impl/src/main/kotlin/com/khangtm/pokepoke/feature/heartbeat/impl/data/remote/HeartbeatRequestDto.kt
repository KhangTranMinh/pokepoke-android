package com.khangtm.pokepoke.feature.heartbeat.impl.data.remote

import kotlinx.serialization.Serializable

@Serializable
internal data class HeartbeatRequestDto(
    val installationId: String,
    val platform: String,
    val flavor: String,
    val appVersion: String,
    val buildNumber: Long,
    val osVersion: String,
    val deviceModel: String,
    val locale: String,
    val pushEnabled: Boolean,
)
