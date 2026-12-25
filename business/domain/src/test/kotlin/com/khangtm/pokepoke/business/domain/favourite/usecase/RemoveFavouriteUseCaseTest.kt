package com.khangtm.pokepoke.business.domain.favourite.usecase

import com.khangtm.pokepoke.business.domain.favourite.repository.FakeFavouriteRepository
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RemoveFavouriteUseCaseTest {

    private val repository = FakeFavouriteRepository()
    private val useCase = RemoveFavouriteUseCaseImpl(repository)

    @Test
    fun `removes the favourite`() = runTest {
        repository.toggle(1)
        repository.toggle(2)
        assertEquals(AppResult.Success(Unit), useCase(1))
        assertEquals(listOf(2), (repository.observeFavourites().first() as com.khangtm.pokepoke.core.common.DataResult.Success).value.map { it.pokemonId })
    }

    @Test
    fun `a write error becomes an AppError`() = runTest {
        repository.failWith = DataError.Local.Write(IllegalStateException("x"))
        assertEquals(true, useCase(1) is AppResult.Failure)
    }
}
