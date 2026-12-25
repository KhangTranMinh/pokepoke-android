package com.khangtm.pokepoke.feature.explore.impl.presentation.explore

import androidx.annotation.DrawableRes
import com.khangtm.pokepoke.ui.common.UiText

internal data class ExploreUiState(
    /** Null while the flags are being read. */
    val cards: List<ExploreCardUiState>? = null,
    /** True while signed out. */
    val showsLoginHint: Boolean = false,
)

internal data class ExploreCardUiState(
    val id: String,
    val title: UiText,
    val description: UiText,
    val actionLabel: UiText,
    @param:DrawableRes val illustration: Int,
)
