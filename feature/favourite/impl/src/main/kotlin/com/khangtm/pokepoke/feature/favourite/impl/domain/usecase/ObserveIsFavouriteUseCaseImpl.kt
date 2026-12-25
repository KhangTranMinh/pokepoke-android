package com.khangtm.pokepoke.feature.favourite.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.favourite.api.ObserveIsFavouriteUseCase
import com.khangtm.pokepoke.feature.favourite.impl.domain.repository.FavouriteRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class ObserveIsFavouriteUseCaseImpl @Inject constructor(
    private val repository: FavouriteRepository,
) : ObserveIsFavouriteUseCase {
    override fun invoke(pokemonId: Int): Flow<AppResult<Boolean>> =
        repository.observeIsFavourite(pokemonId).toAppResult()
}
