package com.khangtm.pokepoke.feature.analytics.api

/** `:app` calls it once in `Application.onCreate()` (main thread). */
fun interface AnalyticsStarter {
    fun start()
}
