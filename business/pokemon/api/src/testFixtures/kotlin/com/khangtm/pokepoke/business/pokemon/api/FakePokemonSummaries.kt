package com.khangtm.pokepoke.business.pokemon.api

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update

/** The stored Pokémon summaries, in memory: what one use case remembers the other one observes. */
class FakePokemonSummaries : ObservePokemonSummariesUseCase, RememberPokemonSummariesUseCase {

    private val stored = MutableStateFlow<Map<Int, PokemonSummary>>(emptyMap())
    private val failure = MutableStateFlow<AppError?>(null)

    /** Not null: both use cases return this failure and nothing is stored. */
    var failWith: AppError?
        get() = failure.value
        set(value) {
            failure.value = value
        }

    fun seed(vararg summaries: PokemonSummary) = stored.update { all -> all + summaries.associateBy { it.id } }

    override fun invoke(ids: List<Int>): Flow<AppResult<List<PokemonSummary>>> = combine(stored, failure) { all, error ->
        if (error != null) AppResult.Failure(error) else AppResult.Success(ids.mapNotNull { all[it] })
    }.distinctUntilChanged()

    override suspend fun invoke(summaries: List<PokemonSummary>): AppResult<Unit> {
        failWith?.let { return AppResult.Failure(it) }
        stored.update { all -> all + summaries.associateBy { it.id } }
        return AppResult.Success(Unit)
    }
}
