package com.khangtm.pokepoke.feature.appearance.impl.domain.model

import com.khangtm.pokepoke.feature.appearance.api.Appearance

/** What the picker needs on top of [Appearance]; [frames] and [themes] are in the server's order. */
internal data class AppearanceDetails(
    val appearance: Appearance,
    val frames: List<FrameOption>,
    val themes: List<ThemeOption> = emptyList(),
)
