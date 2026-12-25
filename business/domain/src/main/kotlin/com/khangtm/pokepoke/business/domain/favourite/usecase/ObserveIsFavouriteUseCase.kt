package com.khangtm.pokepoke.business.domain.favourite.usecase

import com.khangtm.pokepoke.business.domain.favourite.repository.FavouriteRepository
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

fun interface ObserveIsFavouriteUseCase {
    operator fun invoke(pokemonId: Int): Flow<AppResult<Boolean>>
}

internal class ObserveIsFavouriteUseCaseImpl @Inject constructor(
    private val repository: FavouriteRepository,
) : ObserveIsFavouriteUseCase {
    override fun invoke(pokemonId: Int): Flow<AppResult<Boolean>> =
        repository.observeIsFavourite(pokemonId).toAppResult()
}
