package com.khangtm.pokepoke.feature.favourite.impl.domain.usecase

import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.favourite.api.FakeFavourites
import com.khangtm.pokepoke.feature.favourite.api.ObserveIsFavouriteUseCase
import com.khangtm.pokepoke.feature.favourite.api.ToggleFavouriteUseCase
import com.khangtm.pokepoke.feature.favourite.impl.domain.model.FavouritePokemon
import kotlinx.coroutines.flow.map

/**
 * All six favourite use cases over one state: [FakeFavourites] (the two public ones) plus the four of this module.
 *
 * - [summaries]: Pokémon the observe use case can show; ids without a summary are skipped.
 * - [ids] / [failWith] are those of [FakeFavourites].
 *
 * The state has no `added_at`: `addedAtEpochMillis` in [observeFavouritePokemon] is a synthetic value that decreases
 * with the position (newest = highest), so the order is still visible.
 */
internal class FakeFavouriteUseCases {

    private val shared = FakeFavourites()

    val ids = shared.ids
    var failWith: AppError? by shared::failWith
    val summaries: MutableMap<Int, PokemonSummary> = mutableMapOf()

    private fun failure(): AppResult.Failure? = failWith?.let { AppResult.Failure(it) }

    val observeIsFavourite: ObserveIsFavouriteUseCase = shared.observeIsFavourite

    val toggle: ToggleFavouriteUseCase = shared.toggle

    val observeFavouritePokemon: ObserveFavouritePokemonUseCase = ObserveFavouritePokemonUseCase {
        ids.map { list ->
            failure() ?: AppResult.Success(
                list.mapIndexedNotNull { index, id ->
                    summaries[id]?.let { FavouritePokemon(it, (list.size - index).toLong()) }
                },
            )
        }
    }

    /** Counts the calls; with [failWith] set it fails and changes nothing. */
    var refreshCount = 0
        private set

    val refresh: RefreshFavouritesUseCase = RefreshFavouritesUseCase {
        refreshCount++
        failure() ?: AppResult.Success(Unit)
    }

    val remove: RemoveFavouriteUseCase = RemoveFavouriteUseCase { id ->
        failure() ?: run {
            ids.value = ids.value - id
            AppResult.Success(Unit)
        }
    }

    val clear: ClearFavouritesUseCase = ClearFavouritesUseCase {
        failure() ?: run {
            ids.value = emptyList()
            AppResult.Success(Unit)
        }
    }
}
