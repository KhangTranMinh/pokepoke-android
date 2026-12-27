package com.khangtm.pokepoke.business.pokemon.impl.domain.usecase

import com.khangtm.pokepoke.business.pokemon.api.ObservePokemonDetailUseCase
import com.khangtm.pokepoke.business.pokemon.api.PokemonDetail
import com.khangtm.pokepoke.business.pokemon.impl.domain.repository.PokemonRepository
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataSnapshot
import com.khangtm.pokepoke.core.common.networkFirst
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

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
