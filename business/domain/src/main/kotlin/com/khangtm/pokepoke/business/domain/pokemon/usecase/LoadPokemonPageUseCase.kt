package com.khangtm.pokepoke.business.domain.pokemon.usecase

import com.khangtm.pokepoke.business.domain.pokemon.repository.PokemonRepository
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.FetchOutcome
import com.khangtm.pokepoke.core.common.runNetworkFirst
import com.khangtm.pokepoke.core.common.toAppError
import javax.inject.Inject
import kotlinx.coroutines.flow.first

const val POKEMON_PAGE_SIZE = 20

/** [visibleCount] is how many items from the start of the list can be shown now. */
data class PageResult(val visibleCount: Int, val isOffline: Boolean, val endReached: Boolean)

fun interface LoadPokemonPageUseCase {
    suspend operator fun invoke(offset: Int): AppResult<PageResult>
}

// The offline check lives in `refresh*` of the data layer (it returns Network.NoConnection immediately), so the
// helpers are called with `isOnline = { true }`.
internal class LoadPokemonPageUseCaseImpl @Inject constructor(
    private val repository: PokemonRepository,
) : LoadPokemonPageUseCase {
    override suspend fun invoke(offset: Int): AppResult<PageResult> {
        val outcome = runNetworkFirst({ true }) { repository.refreshPage(offset, POKEMON_PAGE_SIZE) }
        if (outcome is FetchOutcome.Failed) return AppResult.Failure(outcome.error.toAppError())
        val target = offset + POKEMON_PAGE_SIZE
        val endReached = when (val total = repository.observeTotalCount().first()) {
            is DataResult.Success -> total.value.let { it != null && target >= it }
            is DataResult.Failure -> return AppResult.Failure(total.error.toAppError())
        }
        return when (outcome) {
            FetchOutcome.Fetched -> AppResult.Success(PageResult(target, isOffline = false, endReached = endReached))
            FetchOutcome.Offline -> when (val cached = repository.observeList(target).first()) {
                is DataResult.Success ->
                    if (cached.value.size > offset) {
                        AppResult.Success(PageResult(target, isOffline = true, endReached = endReached))
                    } else {
                        AppResult.Failure(AppError.NoConnection)
                    }
                is DataResult.Failure -> AppResult.Failure(cached.error.toAppError())
            }
            is FetchOutcome.Failed -> AppResult.Failure(outcome.error.toAppError())
        }
    }
}
