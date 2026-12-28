package com.khangtm.pokepoke.business.pokemon.api

import com.khangtm.pokepoke.core.common.AppResult

/** Keeps summaries another source already has (a feature's server list): no list position, detail untouched. */
fun interface RememberPokemonSummariesUseCase {
    suspend operator fun invoke(summaries: List<PokemonSummary>): AppResult<Unit>
}
