package com.khangtm.pokepoke.business.domain.pokemon.usecase

import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.business.domain.pokemon.repository.PokemonRepository
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

fun interface ObservePokemonListUseCase {
    operator fun invoke(limit: Int): Flow<AppResult<List<PokemonSummary>>>
}

internal class ObservePokemonListUseCaseImpl @Inject constructor(
    private val repository: PokemonRepository,
) : ObservePokemonListUseCase {
    override fun invoke(limit: Int): Flow<AppResult<List<PokemonSummary>>> =
        repository.observeList(limit).toAppResult()
}
