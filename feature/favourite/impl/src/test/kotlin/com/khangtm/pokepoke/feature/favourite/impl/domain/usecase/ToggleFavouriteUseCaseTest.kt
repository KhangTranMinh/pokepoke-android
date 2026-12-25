package com.khangtm.pokepoke.feature.favourite.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.feature.favourite.impl.domain.repository.FakeFavouriteRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ToggleFavouriteUseCaseTest {

    private val repository = FakeFavouriteRepository()
    private val useCase = ToggleFavouriteUseCaseImpl(repository)

    @Test
    fun `returns the state after the toggle`() = runTest {
        assertEquals(AppResult.Success(true), useCase(1))
        assertEquals(AppResult.Success(false), useCase(1))
    }

    @Test
    fun `a write error becomes an AppError`() = runTest {
        val cause = IllegalStateException("x")
        repository.failWith = DataError.Local.Write(cause)
        assertEquals(AppResult.Failure(AppError.Unknown(cause)), useCase(1))
    }
}

class ToggleFavouriteServerErrorTest {

    @Test
    fun `a favourite limit from the server keeps its error code`() = runTest {
        val repository = FakeFavouriteRepository()
        repository.failWith = DataError.Network.Http(409, "favourite_limit_reached")
        assertEquals(
            AppResult.Failure(AppError.Server(409, "favourite_limit_reached")),
            ToggleFavouriteUseCaseImpl(repository)(1),
        )
    }
}
