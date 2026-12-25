package com.khangtm.pokepoke.feature.favourite.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.favourite.impl.domain.repository.FavouriteRepository
import javax.inject.Inject

/** Pulls the signed-in user's favourites from the server into the local cache (`FavouriteRepository.refresh`). */
internal fun interface RefreshFavouritesUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class RefreshFavouritesUseCaseImpl @Inject constructor(
    private val repository: FavouriteRepository,
) : RefreshFavouritesUseCase {
    override suspend fun invoke(): AppResult<Unit> = repository.refresh().toAppResult()
}
