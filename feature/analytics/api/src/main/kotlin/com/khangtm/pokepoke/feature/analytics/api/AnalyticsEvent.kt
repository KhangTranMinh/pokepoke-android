package com.khangtm.pokepoke.feature.analytics.api

/**
 * One event of backend `docs/api.md` §15.3. [properties] holds only fixed values of the app and numeric ids, never
 * anything the user typed. `pokemonId` is sent as a number.
 */
data class AnalyticsEvent(val name: String, val properties: Map<String, String> = emptyMap())
