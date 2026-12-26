package com.khangtm.pokepoke.feature.favourite.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.favourite.impl.domain.repository.FavouriteRepository
import javax.inject.Inject

internal fun interface RemoveFavouriteUseCase {
    suspend operator fun invoke(pokemonId: Int): AppResult<Unit>
}

internal class RemoveFavouriteUseCaseImpl @Inject constructor(
    private val repository: FavouriteRepository,
) : RemoveFavouriteUseCase {
    override suspend fun invoke(pokemonId: Int): AppResult<Unit> = repository.remove(pokemonId).toAppResult()
}
