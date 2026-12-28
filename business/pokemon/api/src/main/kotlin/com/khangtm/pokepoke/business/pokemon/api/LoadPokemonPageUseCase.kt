package com.khangtm.pokepoke.business.pokemon.api

import com.khangtm.pokepoke.core.common.AppResult

const val POKEMON_PAGE_SIZE = 20

/** [visibleCount] is how many items from the start of the list can be shown now. */
data class PageResult(val visibleCount: Int, val isOffline: Boolean, val endReached: Boolean)

fun interface LoadPokemonPageUseCase {
    suspend operator fun invoke(offset: Int): AppResult<PageResult>
}
