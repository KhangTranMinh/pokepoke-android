package com.khangtm.pokepoke.feature.favourite.impl.domain.usecase

import app.cash.turbine.test
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.feature.favourite.impl.domain.repository.FakeFavouriteRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveIsFavouriteUseCaseTest {

    private val repository = FakeFavouriteRepository()
    private val useCase = ObserveIsFavouriteUseCaseImpl(repository)

    @Test
    fun `follows toggle`() = runTest {
        useCase(1).test {
            assertEquals(AppResult.Success(false), awaitItem())
            repository.toggle(1)
            assertEquals(AppResult.Success(true), awaitItem())
        }
    }

    @Test
    fun `a data error becomes an AppError`() = runTest {
        val cause = IllegalStateException("x")
        repository.failWith = DataError.Local.Read(cause)
        assertEquals(AppResult.Failure(AppError.Unknown(cause)), useCase(1).first())
    }
}
