package com.khangtm.pokepoke.feature.favourite.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.favourite.impl.domain.repository.FavouriteRepository
import javax.inject.Inject

internal fun interface ClearFavouritesUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class ClearFavouritesUseCaseImpl @Inject constructor(
    private val repository: FavouriteRepository,
) : ClearFavouritesUseCase {
    override suspend fun invoke(): AppResult<Unit> = repository.clear().toAppResult()
}
