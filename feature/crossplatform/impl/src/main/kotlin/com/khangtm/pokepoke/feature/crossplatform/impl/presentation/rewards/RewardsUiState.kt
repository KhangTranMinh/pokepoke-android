package com.khangtm.pokepoke.feature.crossplatform.impl.presentation.rewards

import com.khangtm.pokepoke.ui.state.UiMessage

internal data class RewardsUiState(
    /** "rewards" | "rewards/cart": the screen the page opens on. */
    val startPath: String,
    /** Shown over the page once. */
    val message: UiMessage? = null,
)
