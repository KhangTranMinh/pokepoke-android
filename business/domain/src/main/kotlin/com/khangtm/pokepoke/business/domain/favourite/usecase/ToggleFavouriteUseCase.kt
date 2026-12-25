package com.khangtm.pokepoke.business.domain.favourite.usecase

import com.khangtm.pokepoke.business.domain.favourite.repository.FavouriteRepository
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import javax.inject.Inject

/**
 * `Success(state AFTER the toggle)`: true = just added. Goes to the server (optimistic, undone on error); a
 * `409 favourite_limit_reached` is `Failure(Server(409, "favourite_limit_reached"))`, offline is `Failure(NoConnection)`.
 */
fun interface ToggleFavouriteUseCase {
    suspend operator fun invoke(pokemonId: Int): AppResult<Boolean>
}

internal class ToggleFavouriteUseCaseImpl @Inject constructor(
    private val repository: FavouriteRepository,
) : ToggleFavouriteUseCase {
    override suspend fun invoke(pokemonId: Int): AppResult<Boolean> = repository.toggle(pokemonId).toAppResult()
}
