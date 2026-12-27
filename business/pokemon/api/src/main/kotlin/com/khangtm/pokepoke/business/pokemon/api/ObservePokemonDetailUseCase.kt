package com.khangtm.pokepoke.business.pokemon.api

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataSnapshot
import kotlinx.coroutines.flow.Flow

fun interface ObservePokemonDetailUseCase {
    operator fun invoke(id: Int): Flow<AppResult<DataSnapshot<PokemonDetail>>>
}
