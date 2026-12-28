package com.khangtm.pokepoke.business.pokemon.api

import com.khangtm.pokepoke.core.common.AppResult

/** Maximum number of search results (the backend allows 1..50). */
const val POKEMON_SEARCH_LIMIT = 20

sealed interface SearchOutcome {
    /** [items] is never empty: in server rank order online, in id order offline. */
    data class Found(val items: List<PokemonSummary>, val isOffline: Boolean) : SearchOutcome
    data object NotFound : SearchOutcome
}

fun interface SearchPokemonUseCase {
    suspend operator fun invoke(query: String): AppResult<SearchOutcome>
}
