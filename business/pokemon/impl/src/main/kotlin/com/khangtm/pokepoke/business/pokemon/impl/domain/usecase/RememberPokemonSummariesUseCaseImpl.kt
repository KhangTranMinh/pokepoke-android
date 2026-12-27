package com.khangtm.pokepoke.business.pokemon.impl.domain.usecase

import com.khangtm.pokepoke.business.pokemon.api.PokemonSummary
import com.khangtm.pokepoke.business.pokemon.api.RememberPokemonSummariesUseCase
import com.khangtm.pokepoke.business.pokemon.impl.domain.repository.PokemonRepository
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import javax.inject.Inject

internal class RememberPokemonSummariesUseCaseImpl @Inject constructor(
    private val repository: PokemonRepository,
) : RememberPokemonSummariesUseCase {
    override suspend fun invoke(summaries: List<PokemonSummary>): AppResult<Unit> =
        repository.rememberSummaries(summaries).toAppResult()
}
