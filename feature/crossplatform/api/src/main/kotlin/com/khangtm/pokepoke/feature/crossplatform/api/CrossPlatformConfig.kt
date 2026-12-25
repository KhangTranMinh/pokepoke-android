package com.khangtm.pokepoke.feature.crossplatform.api

/**
 * Value of the flavor, given by `:app` from `configs/env/config.toml`. [demoEnabled] is false in prod: the
 * `debug/cross-platform` deeplink then does nothing, whatever the backend flag says.
 */
data class CrossPlatformConfig(val demoEnabled: Boolean)
