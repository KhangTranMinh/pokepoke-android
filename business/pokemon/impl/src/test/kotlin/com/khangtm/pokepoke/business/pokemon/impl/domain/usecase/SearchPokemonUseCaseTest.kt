package com.khangtm.pokepoke.business.pokemon.impl.domain.usecase

import com.khangtm.pokepoke.business.pokemon.api.PokemonFixtures
import com.khangtm.pokepoke.business.pokemon.api.SearchOutcome
import com.khangtm.pokepoke.business.pokemon.impl.domain.repository.FakePokemonRepository
import com.khangtm.pokepoke.business.pokemon.impl.domain.repository.PokemonRepository
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchPokemonUseCaseTest {

    private val repository = FakePokemonRepository().apply {
        serverList = listOf(PokemonFixtures.bulbasaur, PokemonFixtures.pikachu)
        serverDetails = mapOf(26 to PokemonFixtures.pikachuDetail.copy(summary = PokemonFixtures.raichu))
    }
    private val useCase = SearchPokemonUseCaseImpl(repository)

    @Test
    fun `blank query is NotFound without calling the repository`() = runTest {
        assertEquals(AppResult.Success(SearchOutcome.NotFound), useCase("   "))
        assertEquals(0, repository.refreshCalls)
    }

    @Test
    fun `online results are Found in server rank order and the query is normalized`() = runTest {
        repository.serverSearch = mapOf("pikahcu" to listOf(PokemonFixtures.raichu, PokemonFixtures.pikachu))
        assertEquals(
            AppResult.Success(
                SearchOutcome.Found(listOf(PokemonFixtures.raichu, PokemonFixtures.pikachu), isOffline = false),
            ),
            useCase("  PIKAHCU "),
        )
    }

    @Test
    fun `online with several matches returns all of them`() = runTest {
        repository.serverSearch = mapOf("saur" to listOf(PokemonFixtures.bulbasaur, PokemonFixtures.ivysaur))
        assertEquals(
            AppResult.Success(SearchOutcome.Found(listOf(PokemonFixtures.bulbasaur, PokemonFixtures.ivysaur), false)),
            useCase("SAUR"),
        )
    }

    @Test
    fun `online with no results is NotFound`() = runTest {
        assertEquals(AppResult.Success(SearchOutcome.NotFound), useCase("missingno"))
    }

    @Test
    fun `offline with cached matches is Found offline in id order`() = runTest {
        repository.seedSummary(PokemonFixtures.raichu)
        repository.seedSummary(PokemonFixtures.pikachu)
        repository.refreshError = DataError.Network.NoConnection
        assertEquals(
            AppResult.Success(SearchOutcome.Found(listOf(PokemonFixtures.pikachu, PokemonFixtures.raichu), true)),
            useCase("chu"),
        )
    }

    @Test
    fun `a timeout also falls back to the cache`() = runTest {
        repository.seedSummary(PokemonFixtures.pikachu)
        repository.refreshError = DataError.Network.Timeout
        assertEquals(
            AppResult.Success(SearchOutcome.Found(listOf(PokemonFixtures.pikachu), isOffline = true)),
            useCase("pikachu"),
        )
    }

    @Test
    fun `offline without a cached match is NoConnection`() = runTest {
        repository.refreshError = DataError.Network.NoConnection
        assertEquals(AppResult.Failure(AppError.NoConnection), useCase("pikachu"))
    }

    @Test
    fun `offline with a cache read error is that error`() = runTest {
        val cause = IllegalStateException("x")
        repository.refreshError = DataError.Network.NoConnection
        val failing = object : PokemonRepository by repository {
            override fun observeSearchLocal(query: String, limit: Int) = flowOf(
                DataResult.Failure(DataError.Local.Read(cause)),
            )
        }
        assertEquals(AppResult.Failure(AppError.Unknown(cause)), SearchPokemonUseCaseImpl(failing)("pikachu"))
    }

    @Test
    fun `400 invalid_parameter from the API is a NotFound outcome`() = runTest {
        repository.refreshError = DataError.Network.Http(400, "invalid_parameter")
        assertEquals(AppResult.Success(SearchOutcome.NotFound), useCase("mr. mime"))
    }

    @Test
    fun `404 is NotFound`() = runTest {
        repository.refreshError = DataError.NotFound
        assertEquals(AppResult.Success(SearchOutcome.NotFound), useCase("pikachu"))
    }

    @Test
    fun `other errors are failures`() = runTest {
        repository.refreshError = DataError.Network.Http(503, "not_ready")
        assertEquals(AppResult.Failure(AppError.Server(503, "not_ready")), useCase("pikachu"))
        repository.refreshError = DataError.Network.Http(400, "invalid_body")
        assertEquals(AppResult.Failure(AppError.Server(400, "invalid_body")), useCase("pikachu"))
        val cause = IllegalStateException("x")
        repository.refreshError = DataError.Network.Parse(cause)
        assertEquals(AppResult.Failure(AppError.Unknown(cause)), useCase("pikachu"))
    }

    @Test
    fun `fetched but unreadable cache is a failure`() = runTest {
        val cause = IllegalStateException("x")
        val failing = object : PokemonRepository by repository {
            override fun observeSummaries(ids: List<Int>) = flowOf(
                DataResult.Failure(DataError.Local.Read(cause)),
            )
        }
        assertEquals(AppResult.Failure(AppError.Unknown(cause)), SearchPokemonUseCaseImpl(failing)("pikachu"))
    }
}
