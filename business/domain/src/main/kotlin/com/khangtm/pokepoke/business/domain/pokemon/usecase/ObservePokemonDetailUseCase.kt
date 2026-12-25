package com.khangtm.pokepoke.business.domain.pokemon.usecase

import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonDetail
import com.khangtm.pokepoke.business.domain.pokemon.repository.PokemonRepository
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataSnapshot
import com.khangtm.pokepoke.core.common.networkFirst
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

fun interface ObservePokemonDetailUseCase {
    operator fun invoke(id: Int): Flow<AppResult<DataSnapshot<PokemonDetail>>>
}

// The offline check lives in `refresh*` of the data layer (it returns Network.NoConnection immediately), so the
// helpers are called with `isOnline = { true }`.
internal class ObservePokemonDetailUseCaseImpl @Inject constructor(
    private val repository: PokemonRepository,
) : ObservePokemonDetailUseCase {
    override fun invoke(id: Int): Flow<AppResult<DataSnapshot<PokemonDetail>>> = networkFirst(
        isOnline = { true },
        fetch = { repository.refreshDetail(id) },
        observe = { repository.observeDetail(id) },
    )
}
