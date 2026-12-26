package com.khangtm.pokepoke.feature.favourite.api

import com.khangtm.pokepoke.core.common.AppResult

/**
 * `Success(state AFTER the toggle)`: true = just added. Goes to the server (optimistic, undone on error); a
 * `409 favourite_limit_reached` is `Failure(Server(409, "favourite_limit_reached"))`, offline is `Failure(NoConnection)`.
 */
fun interface ToggleFavouriteUseCase {
    suspend operator fun invoke(pokemonId: Int): AppResult<Boolean>
}
