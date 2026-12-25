package com.khangtm.pokepoke.feature.appupdate.impl.data.remote

import kotlinx.serialization.Serializable

@Serializable
internal data class AppConfigDto(
    val minVersion: String? = null,
    val latestVersion: String? = null,
    val updateUrl: String? = null,
)
