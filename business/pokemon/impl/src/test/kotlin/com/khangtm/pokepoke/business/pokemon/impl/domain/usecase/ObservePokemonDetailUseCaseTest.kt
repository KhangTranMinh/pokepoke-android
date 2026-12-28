package com.khangtm.pokepoke.business.pokemon.impl.domain.usecase

import app.cash.turbine.test
import com.khangtm.pokepoke.business.pokemon.api.PokemonFixtures
import com.khangtm.pokepoke.business.pokemon.impl.domain.repository.FakePokemonRepository
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataSnapshot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObservePokemonDetailUseCaseTest {

    private val repository = FakePokemonRepository().apply {
        serverDetails = mapOf(1 to PokemonFixtures.bulbasaurDetail)
    }
    private val useCase = ObservePokemonDetailUseCaseImpl(repository)

    @Test
    fun `online fetches then emits the detail as not offline`() = runTest {
        assertEquals(
            AppResult.Success(DataSnapshot(PokemonFixtures.bulbasaurDetail, isOffline = false)),
            useCase(1).first(),
        )
        assertEquals(1, repository.refreshCalls)
    }

    @Test
    fun `offline with a cached detail emits it as offline`() = runTest {
        repository.seedDetail(PokemonFixtures.bulbasaurDetail)
        repository.refreshError = DataError.Network.NoConnection
        assertEquals(
            AppResult.Success(DataSnapshot(PokemonFixtures.bulbasaurDetail, isOffline = true)),
            useCase(1).first(),
        )
    }

    @Test
    fun `offline without a cached detail is NoConnection`() = runTest {
        repository.refreshError = DataError.Network.Timeout
        assertEquals(AppResult.Failure(AppError.NoConnection), useCase(1).first())
    }

    @Test
    fun `an unknown id is NotFound`() = runTest {
        assertEquals(AppResult.Failure(AppError.NotFound), useCase(999).first())
    }

    @Test
    fun `a server error is reported without reading the cache`() = runTest {
        repository.seedDetail(PokemonFixtures.bulbasaurDetail)
        repository.refreshError = DataError.Network.Http(500)
        useCase(1).test {
            assertEquals(AppResult.Failure(AppError.Server(500)), awaitItem())
            awaitComplete()
        }
    }
}
