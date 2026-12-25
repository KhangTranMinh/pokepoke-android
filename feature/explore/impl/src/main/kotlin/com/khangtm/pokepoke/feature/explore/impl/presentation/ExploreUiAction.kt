package com.khangtm.pokepoke.feature.explore.impl.presentation

internal sealed interface ExploreUiAction {
    data class CardClicked(val id: String) : ExploreUiAction
}
