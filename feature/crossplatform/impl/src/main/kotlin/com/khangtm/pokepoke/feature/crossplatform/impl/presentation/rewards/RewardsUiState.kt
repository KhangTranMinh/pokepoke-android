package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.rewards

import com.khangtm.pokepoke.ui.common.UiMessage

internal data class RewardsUiState(
    /** "rewards" | "rewards/cart": the screen the page opens on. */
    val startPath: String,
    /** api.md §20; the app has no themes yet. */
    val themeId: String? = null,
    /** Shown over the page once. */
    val message: UiMessage? = null,
)
