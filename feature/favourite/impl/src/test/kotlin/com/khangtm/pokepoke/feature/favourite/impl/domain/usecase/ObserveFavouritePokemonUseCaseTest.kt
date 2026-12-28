package com.khangtm.pokepoke.feature.favourite.impl.domain.usecase

import app.cash.turbine.test
import com.khangtm.pokepoke.business.pokemon.api.FakePokemonSummaries
import com.khangtm.pokepoke.business.pokemon.api.PokemonFixtures
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.feature.favourite.impl.domain.model.FavouriteEntry
import com.khangtm.pokepoke.feature.favourite.impl.domain.model.FavouritePokemon
import com.khangtm.pokepoke.feature.favourite.impl.domain.repository.FakeFavouriteRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveFavouritePokemonUseCaseTest {

    private val favourites = FakeFavouriteRepository(clock = counter())
    private val pokemon = FakePokemonSummaries()
    private val useCase = ObserveFavouritePokemonUseCaseImpl(favourites, pokemon)

    private val bulbasaur = PokemonFixtures.bulbasaur
    private val pikachu = PokemonFixtures.pikachu
    private val eevee = PokemonFixtures.eevee

    private fun counter(): () -> Long {
        var now = 100L
        return { now++ }
    }

    private fun success(vararg items: FavouritePokemon) = AppResult.Success(items.toList())

    @Test
    fun `no favourites gives an empty list`() = runTest {
        assertEquals(success(), useCase().first())
    }

    @Test
    fun `newest first with the addedAt of each entry`() = runTest {
        pokemon.seed(bulbasaur, pikachu, eevee)
        favourites.toggle(bulbasaur.id)
        favourites.toggle(eevee.id)
        favourites.toggle(pikachu.id)
        assertEquals(
            success(FavouritePokemon(pikachu, 102), FavouritePokemon(eevee, 101), FavouritePokemon(bulbasaur, 100)),
            useCase().first(),
        )
    }

    @Test
    fun `an id without a summary is skipped`() = runTest {
        pokemon.seed(bulbasaur)
        favourites.seed(listOf(FavouriteEntry(999, 5), FavouriteEntry(bulbasaur.id, 4)))
        assertEquals(success(FavouritePokemon(bulbasaur, 4)), useCase().first())
    }

    @Test
    fun `updates when a favourite is added or removed`() = runTest {
        pokemon.seed(bulbasaur, pikachu)
        useCase().test {
            assertEquals(success(), awaitItem())
            favourites.toggle(bulbasaur.id)
            assertEquals(success(FavouritePokemon(bulbasaur, 100)), awaitItem())
            favourites.toggle(pikachu.id)
            assertEquals(success(FavouritePokemon(pikachu, 101), FavouritePokemon(bulbasaur, 100)), awaitItem())
            favourites.remove(bulbasaur.id)
            assertEquals(success(FavouritePokemon(pikachu, 101)), awaitItem())
        }
    }

    @Test
    fun `updates when a summary appears later`() = runTest {
        favourites.toggle(bulbasaur.id)
        useCase().test {
            assertEquals(success(), awaitItem())
            pokemon.seed(bulbasaur)
            assertEquals(success(FavouritePokemon(bulbasaur, 100)), awaitItem())
        }
    }

    @Test
    fun `a failure of the favourite repository is a failure`() = runTest {
        val cause = IllegalStateException("fav")
        favourites.failWith = DataError.Local.Read(cause)
        assertEquals(AppResult.Failure(AppError.Unknown(cause)), useCase().first())
    }

    @Test
    fun `a failure to read the pokemon summaries is a failure`() = runTest {
        favourites.toggle(bulbasaur.id)
        pokemon.failWith = AppError.NotFound
        assertEquals(AppResult.Failure(AppError.NotFound), useCase().first())
    }

    @Test
    fun `recovers after the failure is gone`() = runTest {
        pokemon.seed(bulbasaur)
        favourites.toggle(bulbasaur.id)
        useCase().test {
            assertEquals(success(FavouritePokemon(bulbasaur, 100)), awaitItem())
            pokemon.failWith = AppError.Unknown(IllegalStateException("x"))
            assertEquals(true, awaitItem() is AppResult.Failure)
            pokemon.failWith = null
            assertEquals(success(FavouritePokemon(bulbasaur, 100)), awaitItem())
        }
    }
}
