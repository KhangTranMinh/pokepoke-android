package com.khangtm.pokepoke.business.domain.pokemon.usecase

import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.business.domain.pokemon.repository.PokemonRepository
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.runNetworkFirst
import com.khangtm.pokepoke.core.common.toAppError
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Maximum number of search results (the backend allows 1..50). */
const val POKEMON_SEARCH_LIMIT = 20

sealed interface SearchOutcome {
    /** [items] is never empty: in server rank order online, in id order offline. */
    data class Found(val items: List<PokemonSummary>, val isOffline: Boolean) : SearchOutcome
    data object NotFound : SearchOutcome
}

fun interface SearchPokemonUseCase {
    suspend operator fun invoke(query: String): AppResult<SearchOutcome>
}

internal class SearchPokemonUseCaseImpl @Inject constructor(
    private val repository: PokemonRepository,
) : SearchPokemonUseCase {
    override suspend fun invoke(query: String): AppResult<SearchOutcome> {
        val normalized = query.trim().lowercase()
        if (normalized.isEmpty()) return AppResult.Success(SearchOutcome.NotFound)
        return when (val refreshed = repository.refreshSearch(normalized)) {
            is DataResult.Success ->
                if (refreshed.value.isEmpty()) AppResult.Success(SearchOutcome.NotFound) else readRanked(refreshed.value)
            is DataResult.Failure -> when (val error = refreshed.error) {
                // Confirmed offline or too slow: use the cache (same rule as `runNetworkFirst`).
                DataError.Network.NoConnection, DataError.Network.Timeout -> readOffline(normalized)
                DataError.NotFound -> AppResult.Success(SearchOutcome.NotFound)
                // A query the backend does not accept (e.g. punctuation) cannot match anything.
                is DataError.Network.Http ->
                    if (error.code == HTTP_BAD_REQUEST && error.errorCode == INVALID_PARAMETER) {
                        AppResult.Success(SearchOutcome.NotFound)
                    } else {
                        AppResult.Failure(error.toAppError())
                    }
                else -> AppResult.Failure(error.toAppError())
            }
        }
    }

    private suspend fun readRanked(ids: List<Int>): AppResult<SearchOutcome> =
        when (val read = repository.observeSummaries(ids).first()) {
            is DataResult.Success ->
                if (read.value.isEmpty()) {
                    AppResult.Success(SearchOutcome.NotFound)
                } else {
                    AppResult.Success(SearchOutcome.Found(read.value, isOffline = false))
                }
            is DataResult.Failure -> AppResult.Failure(read.error.toAppError())
        }

    private suspend fun readOffline(query: String): AppResult<SearchOutcome> =
        when (val read = repository.observeSearchLocal(query, POKEMON_SEARCH_LIMIT).first()) {
            is DataResult.Success ->
                if (read.value.isEmpty()) {
                    // Nothing cached matches, but offline we cannot know whether the server has something.
                    AppResult.Failure(AppError.NoConnection)
                } else {
                    AppResult.Success(SearchOutcome.Found(read.value, isOffline = true))
                }
            is DataResult.Failure -> AppResult.Failure(read.error.toAppError())
        }

    private companion object {
        const val HTTP_BAD_REQUEST = 400
        const val INVALID_PARAMETER = "invalid_parameter"
    }
}
