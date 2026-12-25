package com.khangtm.pokepoke.business.domain.favourite.usecase

import com.khangtm.pokepoke.business.domain.favourite.repository.FakeFavouriteRepository
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ClearFavouritesUseCaseTest {

    private val repository = FakeFavouriteRepository()
    private val useCase = ClearFavouritesUseCaseImpl(repository)

    @Test
    fun `clears all favourites`() = runTest {
        repository.toggle(1)
        assertEquals(AppResult.Success(Unit), useCase())
        assertEquals(AppResult.Success(false), ObserveIsFavouriteUseCaseImpl(repository)(1).first())
    }

    @Test
    fun `a write error becomes an AppError`() = runTest {
        val cause = IllegalStateException("x")
        repository.failWith = DataError.Local.Write(cause)
        assertEquals(AppResult.Failure(AppError.Unknown(cause)), useCase())
    }
}
