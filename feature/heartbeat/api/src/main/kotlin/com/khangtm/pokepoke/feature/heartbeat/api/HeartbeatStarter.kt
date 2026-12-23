package com.khangtm.pokepoke.feature.heartbeat.api

/**
 * Starts reporting: `:app` calls it once in `Application.onCreate()` (main thread). Sends when the app comes to the
 * foreground, and at once when the user signs in / out, the language or the notification permission changes.
 */
fun interface HeartbeatStarter {
    fun start()
}
