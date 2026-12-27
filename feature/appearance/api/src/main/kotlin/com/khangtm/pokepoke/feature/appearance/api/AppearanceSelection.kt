package com.khangtm.pokepoke.feature.appearance.api

/**
 * What a user picked, or what of it they are entitled to (backend `docs/api.md` §20.1). Null = the default. Ids are the
 * server's: one this version does not know is drawn as the default and sent back unchanged.
 */
data class AppearanceSelection(
    val avatarPokemonId: Int?,
    val frameId: String?,
    val themeId: String?,
    /** Only iOS has app icons: Android only ever sends it back. */
    val iconId: String?,
)
