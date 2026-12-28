package com.khangtm.pokepoke.business.pokemon.impl.domain.usecase

import com.khangtm.pokepoke.business.pokemon.api.PageResult
import com.khangtm.pokepoke.business.pokemon.api.PokemonFixtures
import com.khangtm.pokepoke.business.pokemon.api.PokemonSummary
import com.khangtm.pokepoke.business.pokemon.impl.domain.repository.FakePokemonRepository
import com.khangtm.pokepoke.business.pokemon.impl.domain.repository.PokemonRepository
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

private fun page(from: Int, count: Int): List<PokemonSummary> =
    (from until from + count).map { PokemonFixtures.summary(it + 1, "p${it + 1}") }

class LoadPokemonPageUseCaseTest {

    private val repository = FakePokemonRepository().apply { serverList = page(0, 45) }
    private val useCase = LoadPokemonPageUseCaseImpl(repository)

    @Test
    fun `fetched first page shows 20 items and is not the end`() = runTest {
        assertEquals(AppResult.Success(PageResult(20, isOffline = false, endReached = false)), useCase(0))
        assertEquals(1, repository.refreshCalls)
        assertEquals(20, repository.observeList(100).first().let { (it as DataResult.Success).value.size })
    }

    @Test
    fun `fetched last page reaches the end`() = runTest {
        useCase(0)
        useCase(20)
        assertEquals(AppResult.Success(PageResult(60, isOffline = false, endReached = true)), useCase(40))
    }

    @Test
    fun `fetched page that ends exactly at the total reaches the end`() = runTest {
        repository.serverList = page(0, 40)
        useCase(0)
        assertEquals(AppResult.Success(PageResult(40, isOffline = false, endReached = true)), useCase(20))
    }

    @Test
    fun `offline with an extra cached item shows the page as offline`() = runTest {
        repository.seedList(page(0, 25), 0, 45)
        repository.refreshError = DataError.Network.NoConnection
        assertEquals(AppResult.Success(PageResult(40, isOffline = true, endReached = false)), useCase(20))
    }

    @Test
    fun `timeout is treated as offline`() = runTest {
        repository.seedList(page(0, 5), 0, 45)
        repository.refreshError = DataError.Network.Timeout
        assertEquals(AppResult.Success(PageResult(20, isOffline = true, endReached = false)), useCase(0))
    }

    @Test
    fun `offline reports the end when the cached total is reached`() = runTest {
        repository.seedList(page(0, 45), 0, 45)
        repository.refreshError = DataError.Network.NoConnection
        assertEquals(AppResult.Success(PageResult(60, isOffline = true, endReached = true)), useCase(40))
    }

    @Test
    fun `offline without any new item is NoConnection`() = runTest {
        repository.seedList(page(0, 20), 0, 45)
        repository.refreshError = DataError.Network.NoConnection
        assertEquals(AppResult.Failure(AppError.NoConnection), useCase(20))
    }

    @Test
    fun `offline with an empty cache is NoConnection`() = runTest {
        repository.refreshError = DataError.Network.NoConnection
        assertEquals(AppResult.Failure(AppError.NoConnection), useCase(0))
    }

    @Test
    fun `a server error fails without reading the cache`() = runTest {
        repository.seedList(page(0, 40), 0, 45)
        repository.refreshError = DataError.Network.Http(500)
        assertEquals(AppResult.Failure(AppError.Server(500)), useCase(20))
    }

    @Test
    fun `a failure reading the total is returned`() = runTest {
        val cause = IllegalStateException("x")
        val fake = FakePokemonRepository()
        fake.failWith = DataError.Local.Read(cause)
        // failWith makes refresh fail first (Failed), so the total is not read.
        assertEquals(AppResult.Failure(AppError.Unknown(cause)), LoadPokemonPageUseCaseImpl(fake)(0))
    }

    @Test
    fun `a failure reading the total after a successful fetch is returned`() = runTest {
        val cause = IllegalStateException("x")
        val failing = object : PokemonRepository by repository {
            override fun observeTotalCount() = flowOf(
                DataResult.Failure(DataError.Local.Read(cause)),
            )
        }
        assertEquals(AppResult.Failure(AppError.Unknown(cause)), LoadPokemonPageUseCaseImpl(failing)(0))
    }

    @Test
    fun `a failure reading the cached list when offline is returned`() = runTest {
        val cause = IllegalStateException("x")
        repository.refreshError = DataError.Network.NoConnection
        val failing = object : PokemonRepository by repository {
            override fun observeList(limit: Int) = flowOf(
                DataResult.Failure(DataError.Local.Read(cause)),
            )
        }
        assertEquals(AppResult.Failure(AppError.Unknown(cause)), LoadPokemonPageUseCaseImpl(failing)(0))
    }
}
