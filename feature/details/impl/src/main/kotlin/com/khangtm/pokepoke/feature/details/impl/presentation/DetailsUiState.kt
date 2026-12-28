package com.khangtm.pokepoke.feature.details.impl.presentation

import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonDetail
import com.khangtm.pokepoke.ui.state.LoadState
import com.khangtm.pokepoke.ui.state.UiMessage

/** `message` is separate from `content`, so the snackbar of a toggle survives a reload of the content. */
internal data class DetailsUiState(
    val content: LoadState<PokemonDetail> = LoadState.Loading,
    val isFavourite: Boolean = false,
    val message: UiMessage? = null,
)
