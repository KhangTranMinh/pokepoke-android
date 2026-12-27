package com.khangtm.pokepoke.feature.appearance.impl.domain.model

/** One thing the user changes: everything else is sent back as the server has it. */
internal sealed interface AppearanceChange {
    data class Avatar(val pokemonId: Int?) : AppearanceChange
    data class Frame(val frameId: String?) : AppearanceChange
    data class Theme(val themeId: String?) : AppearanceChange
}
