package com.khangtm.pokepoke.feature.explore.impl.presentation.explore

internal sealed interface ExploreUiAction {
    data class CardClicked(val id: String) : ExploreUiAction
}
