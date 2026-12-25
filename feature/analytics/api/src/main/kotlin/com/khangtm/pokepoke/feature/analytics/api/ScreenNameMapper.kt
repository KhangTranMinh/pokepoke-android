package com.khangtm.pokepoke.feature.analytics.api

import androidx.navigation3.runtime.NavKey

/** [screen] is a name of backend `docs/api.md` §15.3; [pokemonId] only for `details`. */
data class ScreenView(val screen: String, val pokemonId: Int? = null)

/**
 * Extension point: every `feature:impl` with screens registers one (Hilt `@IntoSet`) naming its own keys, null for the
 * others. A key that no mapper knows is not recorded.
 */
fun interface ScreenNameMapper {
    fun map(key: NavKey): ScreenView?
}
