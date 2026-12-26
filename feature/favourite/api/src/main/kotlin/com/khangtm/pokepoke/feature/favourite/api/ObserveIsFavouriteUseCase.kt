package com.khangtm.pokepoke.feature.favourite.api

import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.flow.Flow

fun interface ObserveIsFavouriteUseCase {
    operator fun invoke(pokemonId: Int): Flow<AppResult<Boolean>>
}
