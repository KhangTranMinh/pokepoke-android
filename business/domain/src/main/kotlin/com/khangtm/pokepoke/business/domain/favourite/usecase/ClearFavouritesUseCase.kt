package com.khangtm.pokepoke.business.domain.favourite.usecase

import com.khangtm.pokepoke.business.domain.favourite.repository.FavouriteRepository
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import javax.inject.Inject

fun interface ClearFavouritesUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class ClearFavouritesUseCaseImpl @Inject constructor(
    private val repository: FavouriteRepository,
) : ClearFavouritesUseCase {
    override suspend fun invoke(): AppResult<Unit> = repository.clear().toAppResult()
}
