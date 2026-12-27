package com.khangtm.pokepoke.feature.appearance.impl.presentation.avatarpicker

import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.ui.common.LoadMoreState

internal data class AvatarPickerUiState(
    val query: String = "",
    val content: PickerContent = PickerContent.Loading,
    val loadMore: LoadMoreState = LoadMoreState.Idle,
)

internal sealed interface PickerContent {
    data object Loading : PickerContent
    data class Error(val error: AppError) : PickerContent

    /** The list, or what a search found ([isSearch]). */
    data class Items(val items: List<PokemonSummary>, val isSearch: Boolean) : PickerContent
    data object NotFound : PickerContent
}
