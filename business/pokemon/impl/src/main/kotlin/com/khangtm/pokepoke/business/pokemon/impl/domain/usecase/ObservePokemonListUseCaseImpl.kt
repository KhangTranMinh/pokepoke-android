package com.khangtm.pokepoke.business.pokemon.impl.domain.usecase

import com.khangtm.pokepoke.business.pokemon.api.ObservePokemonListUseCase
import com.khangtm.pokepoke.business.pokemon.api.PokemonSummary
import com.khangtm.pokepoke.business.pokemon.impl.domain.repository.PokemonRepository
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class ObservePokemonListUseCaseImpl @Inject constructor(
    private val repository: PokemonRepository,
) : ObservePokemonListUseCase {
    override fun invoke(limit: Int): Flow<AppResult<List<PokemonSummary>>> =
        repository.observeList(limit).toAppResult()
}
