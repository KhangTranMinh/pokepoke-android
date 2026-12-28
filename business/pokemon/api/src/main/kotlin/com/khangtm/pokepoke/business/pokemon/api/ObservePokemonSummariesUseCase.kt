package com.khangtm.pokepoke.business.pokemon.api

import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.flow.Flow

/** The stored Pokémon of [ids], in the order of [ids]; ids that are not stored are skipped. */
fun interface ObservePokemonSummariesUseCase {
    operator fun invoke(ids: List<Int>): Flow<AppResult<List<PokemonSummary>>>
}
