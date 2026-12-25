package com.khangtm.pokepoke.business.domain.favourite.usecase

import com.khangtm.pokepoke.business.domain.favourite.repository.FavouriteRepository
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import javax.inject.Inject

/** Pulls the signed-in user's favourites from the server into the local cache (`FavouriteRepository.refresh`). */
fun interface RefreshFavouritesUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class RefreshFavouritesUseCaseImpl @Inject constructor(
    private val repository: FavouriteRepository,
) : RefreshFavouritesUseCase {
    override suspend fun invoke(): AppResult<Unit> = repository.refresh().toAppResult()
}
