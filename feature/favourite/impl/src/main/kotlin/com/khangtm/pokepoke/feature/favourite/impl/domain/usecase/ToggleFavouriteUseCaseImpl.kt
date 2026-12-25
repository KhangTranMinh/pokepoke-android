package com.khangtm.pokepoke.feature.favourite.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.favourite.api.ToggleFavouriteUseCase
import com.khangtm.pokepoke.feature.favourite.impl.domain.repository.FavouriteRepository
import javax.inject.Inject

internal class ToggleFavouriteUseCaseImpl @Inject constructor(
    private val repository: FavouriteRepository,
) : ToggleFavouriteUseCase {
    override suspend fun invoke(pokemonId: Int): AppResult<Boolean> = repository.toggle(pokemonId).toAppResult()
}
