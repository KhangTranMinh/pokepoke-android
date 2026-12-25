package com.khangtm.pokepoke.feature.appupdate.impl.domain.model

/** The server answered a request with `426 update_required`. */
internal data class UpdateRejection(val minVersion: String?, val updateUrl: String?)
