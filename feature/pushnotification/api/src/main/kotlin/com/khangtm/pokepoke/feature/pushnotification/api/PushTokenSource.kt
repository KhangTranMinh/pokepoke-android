package com.khangtm.pokepoke.feature.pushnotification.api

/** The FCM token of this installation; null when there is none (yet). It must never be logged or shown. */
fun interface PushTokenSource {
    suspend fun current(): String?
}
