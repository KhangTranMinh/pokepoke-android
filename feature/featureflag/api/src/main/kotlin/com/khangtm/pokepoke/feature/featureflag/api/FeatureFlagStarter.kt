package com.khangtm.pokepoke.feature.featureflag.api

/**
 * Keeps the flags fresh: `:app` calls it once in `Application.onCreate()` (main thread). Loads them at start, after
 * sign in / out, and on coming to the foreground when the last load is at least 5 minutes old.
 */
fun interface FeatureFlagStarter {
    fun start()
}
