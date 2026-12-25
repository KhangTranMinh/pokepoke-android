package com.khangtm.pokepoke.business.domain.favourite.usecase

import com.khangtm.pokepoke.business.domain.favourite.repository.FavouriteRepository
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import javax.inject.Inject

fun interface RemoveFavouriteUseCase {
    suspend operator fun invoke(pokemonId: Int): AppResult<Unit>
}

internal class RemoveFavouriteUseCaseImpl @Inject constructor(
    private val repository: FavouriteRepository,
) : RemoveFavouriteUseCase {
    override suspend fun invoke(pokemonId: Int): AppResult<Unit> = repository.remove(pokemonId).toAppResult()
}
