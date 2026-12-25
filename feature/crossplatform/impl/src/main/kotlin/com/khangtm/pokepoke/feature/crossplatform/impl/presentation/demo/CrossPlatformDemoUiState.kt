package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.demo

internal data class CrossPlatformDemoUiState(
    /** "rewards" | "rewards/cart". */
    val startPath: String = "rewards",
    /** api.md §20; the app has no themes yet. */
    val themeId: String? = null,
)
