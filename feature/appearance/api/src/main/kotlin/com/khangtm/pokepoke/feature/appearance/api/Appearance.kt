package com.khangtm.pokepoke.feature.appearance.api

/** Draw [effective], never [selected]: what was picked may not be covered by the plan any more. */
data class Appearance(
    val selected: AppearanceSelection,
    val effective: AppearanceSelection,
    /** The thumbnail of the avatar; null when none is chosen. */
    val avatarImageUrl: String?,
)
