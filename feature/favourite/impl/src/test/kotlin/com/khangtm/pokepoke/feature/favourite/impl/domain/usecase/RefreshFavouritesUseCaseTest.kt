package com.khangtm.pokepoke.feature.favourite.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.feature.favourite.impl.domain.model.FavouriteEntry
import com.khangtm.pokepoke.feature.favourite.impl.domain.repository.FakeFavouriteRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RefreshFavouritesUseCaseTest {

    private val repository = FakeFavouriteRepository()
    private val useCase = RefreshFavouritesUseCaseImpl(repository)

    @Test
    fun `pulls the server list into the repository`() = runTest {
        repository.serverFavourites = listOf(FavouriteEntry(25, 9), FavouriteEntry(1, 5))
        assertEquals(AppResult.Success(Unit), useCase())
        assertEquals(1, repository.refreshCount)
        assertEquals(
            listOf(25, 1),
            (repository.observeFavourites().first() as com.khangtm.pokepoke.core.common.DataResult.Success).value.map { it.pokemonId },
        )
    }

    @Test
    fun `offline and server errors become AppErrors`() = runTest {
        repository.failWith = DataError.Network.NoConnection
        assertEquals(AppResult.Failure(AppError.NoConnection), useCase())
        repository.failWith = DataError.Network.Http(409, "favourite_limit_reached")
        assertEquals(AppResult.Failure(AppError.Server(409, "favourite_limit_reached")), useCase())
    }
}
