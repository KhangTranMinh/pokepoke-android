package com.khangtm.pokepoke.business.pokemon.impl.domain.usecase

import com.khangtm.pokepoke.business.pokemon.api.ObservePokemonSummariesUseCase
import com.khangtm.pokepoke.business.pokemon.api.PokemonSummary
import com.khangtm.pokepoke.business.pokemon.impl.domain.repository.PokemonRepository
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class ObservePokemonSummariesUseCaseImpl @Inject constructor(
    private val repository: PokemonRepository,
) : ObservePokemonSummariesUseCase {
    override fun invoke(ids: List<Int>): Flow<AppResult<List<PokemonSummary>>> =
        repository.observeSummaries(ids).toAppResult()
}
