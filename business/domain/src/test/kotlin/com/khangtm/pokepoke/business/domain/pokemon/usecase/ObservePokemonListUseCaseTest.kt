package com.khangtm.pokepoke.business.domain.pokemon.usecase

import app.cash.turbine.test
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonFixtures
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.business.domain.pokemon.repository.FakePokemonRepository
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObservePokemonListUseCaseTest {

    @Test
    fun `emits the stored list as AppResult`() = runTest {
        val repository = FakePokemonRepository()
        repository.seedList(listOf(PokemonFixtures.bulbasaur, PokemonFixtures.ivysaur), 0, 2)
        val useCase = ObservePokemonListUseCaseImpl(repository)
        assertEquals(
            AppResult.Success(listOf(PokemonFixtures.bulbasaur, PokemonFixtures.ivysaur)),
            useCase(10).first(),
        )
    }

    @Test
    fun `a read error becomes an AppError`() = runTest {
        val repository = FakePokemonRepository()
        val cause = IllegalStateException("x")
        repository.failWith = DataError.Local.Read(cause)
        assertEquals(AppResult.Failure(AppError.Unknown(cause)), ObservePokemonListUseCaseImpl(repository)(10).first())
    }

    @Test
    fun `follows later changes`() = runTest {
        val repository = FakePokemonRepository()
        ObservePokemonListUseCaseImpl(repository)(10).test {
            assertEquals(AppResult.Success(emptyList<PokemonSummary>()), awaitItem())
            repository.seedList(listOf(PokemonFixtures.bulbasaur), 0, 1)
            assertEquals(AppResult.Success(listOf(PokemonFixtures.bulbasaur)), awaitItem())
        }
    }
}
