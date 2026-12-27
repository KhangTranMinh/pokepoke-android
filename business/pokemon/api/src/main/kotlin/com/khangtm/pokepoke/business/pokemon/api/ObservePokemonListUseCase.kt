package com.khangtm.pokepoke.business.pokemon.api

import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.flow.Flow

fun interface ObservePokemonListUseCase {
    operator fun invoke(limit: Int): Flow<AppResult<List<PokemonSummary>>>
}
