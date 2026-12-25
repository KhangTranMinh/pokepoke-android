package com.khangtm.pokepoke.feature.favourite.impl.domain.usecase

import com.khangtm.pokepoke.business.domain.pokemon.repository.PokemonRepository
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.toAppError
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.favourite.impl.domain.model.FavouritePokemon
import com.khangtm.pokepoke.feature.favourite.impl.domain.repository.FavouriteRepository
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * `observeFavourites()` flatMapLatest `PokemonRepository.observeSummaries(ids)`: joins `addedAt`, newest first, skips
 * ids without a summary. A failure at any step is a failure.
 */
internal fun interface ObserveFavouritePokemonUseCase {
    operator fun invoke(): Flow<AppResult<List<FavouritePokemon>>>
}

internal class ObserveFavouritePokemonUseCaseImpl @Inject constructor(
    private val favourites: FavouriteRepository,
    private val pokemon: PokemonRepository,
) : ObserveFavouritePokemonUseCase {
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun invoke(): Flow<AppResult<List<FavouritePokemon>>> =
        favourites.observeFavourites().flatMapLatest { entries ->
            when (entries) {
                is DataResult.Failure -> flowOf(AppResult.Failure(entries.error.toAppError()))
                is DataResult.Success -> {
                    val addedAt = entries.value.associate { it.pokemonId to it.addedAtEpochMillis }
                    pokemon.observeSummaries(entries.value.map { it.pokemonId }).toAppResult().map { result ->
                        when (result) {
                            is AppResult.Failure -> result
                            is AppResult.Success -> AppResult.Success(
                                result.value.mapNotNull { summary ->
                                    addedAt[summary.id]?.let { FavouritePokemon(summary, it) }
                                },
                            )
                        }
                    }
                }
            }
        }
}
