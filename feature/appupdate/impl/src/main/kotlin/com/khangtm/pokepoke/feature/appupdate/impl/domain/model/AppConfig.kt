package com.khangtm.pokepoke.feature.appupdate.impl.domain.model

/** `GET v1/app-config` as the server sent it; versions are not validated here. */
internal data class AppConfig(val minVersion: String?, val latestVersion: String?, val updateUrl: String?)
