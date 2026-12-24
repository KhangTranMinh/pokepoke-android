package com.khangtm.pokepoke.feature.appupdate.impl.data

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

/** Backend `docs/api.md` §12.1; no sign-in needed. */
internal interface AppConfigApi {
    @GET("v1/app-config")
    suspend fun get(@Query("platform") platform: String): AppConfigDto
}

@Serializable
internal data class AppConfigDto(
    val minVersion: String? = null,
    val latestVersion: String? = null,
    val updateUrl: String? = null,
)
