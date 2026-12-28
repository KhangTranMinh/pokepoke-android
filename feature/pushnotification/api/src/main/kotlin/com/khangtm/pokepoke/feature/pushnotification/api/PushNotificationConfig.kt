package com.khangtm.pokepoke.feature.pushnotification.api

/**
 * Provided by `:app` from `BuildConfig.PUSH_TOPIC` (per flavor, `configs/env/config.toml`): the FCM topic this build
 * listens to, e.g. `random-pokemon-dev` (backend docs/api.md §10.1).
 */
data class PushNotificationConfig(val topic: String)

/** Extra of the intent a tap on a push notification sends: the FCM topic of that push (`push_opened`, T38). */
const val EXTRA_PUSH_TOPIC = "com.khangtm.pokepoke.extra.PUSH_TOPIC"
