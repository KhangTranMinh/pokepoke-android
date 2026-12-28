package com.khangtm.pokepoke.feature.pushnotification.impl.data.remote

import kotlinx.serialization.Serializable

/** No `toString` of its own on purpose: the token must not end up in a log. */
@Serializable
internal class PushTokenDto(val token: String)
