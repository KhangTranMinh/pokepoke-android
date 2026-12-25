package com.khangtm.pokepoke.business.domain.di

import com.khangtm.pokepoke.business.domain.pokemon.usecase.LoadPokemonPageUseCase
import com.khangtm.pokepoke.business.domain.pokemon.usecase.LoadPokemonPageUseCaseImpl
import com.khangtm.pokepoke.business.domain.pokemon.usecase.ObservePokemonDetailUseCase
import com.khangtm.pokepoke.business.domain.pokemon.usecase.ObservePokemonDetailUseCaseImpl
import com.khangtm.pokepoke.business.domain.pokemon.usecase.ObservePokemonListUseCase
import com.khangtm.pokepoke.business.domain.pokemon.usecase.ObservePokemonListUseCaseImpl
import com.khangtm.pokepoke.business.domain.pokemon.usecase.SearchPokemonUseCase
import com.khangtm.pokepoke.business.domain.pokemon.usecase.SearchPokemonUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class PokemonDomainModule {
    @Binds
    abstract fun bindObservePokemonList(impl: ObservePokemonListUseCaseImpl): ObservePokemonListUseCase

    @Binds
    abstract fun bindLoadPokemonPage(impl: LoadPokemonPageUseCaseImpl): LoadPokemonPageUseCase

    @Binds
    abstract fun bindSearchPokemon(impl: SearchPokemonUseCaseImpl): SearchPokemonUseCase

    @Binds
    abstract fun bindObservePokemonDetail(impl: ObservePokemonDetailUseCaseImpl): ObservePokemonDetailUseCase
}
