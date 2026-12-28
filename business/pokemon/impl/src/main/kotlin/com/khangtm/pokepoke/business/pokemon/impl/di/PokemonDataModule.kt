package com.khangtm.pokepoke.business.pokemon.impl.di

import android.content.Context
import com.khangtm.pokepoke.business.pokemon.impl.data.local.PokemonDao
import com.khangtm.pokepoke.business.pokemon.impl.data.local.PokemonDatabase
import com.khangtm.pokepoke.business.pokemon.impl.data.local.buildPokemonDatabase
import com.khangtm.pokepoke.business.pokemon.impl.data.remote.PokemonApi
import com.khangtm.pokepoke.business.pokemon.impl.data.repository.PokemonRepositoryImpl
import com.khangtm.pokepoke.business.pokemon.impl.domain.repository.PokemonRepository
import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.create
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class PokemonDataModule {

    @Binds
    abstract fun bindPokemonRepository(impl: PokemonRepositoryImpl): PokemonRepository

    companion object {
        @Provides
        @Singleton
        fun providePokemonApi(factory: ApiServiceFactory): PokemonApi = factory.create()

        @Provides
        @Singleton
        fun providePokemonDatabase(@ApplicationContext context: Context): PokemonDatabase =
            buildPokemonDatabase(context)

        @Provides
        fun providePokemonDao(database: PokemonDatabase): PokemonDao = database.pokemonDao()
    }
}
