package com.khangtm.pokepoke.business.pokemon.impl.di

import com.khangtm.pokepoke.business.pokemon.api.LoadPokemonPageUseCase
import com.khangtm.pokepoke.business.pokemon.api.ObservePokemonDetailUseCase
import com.khangtm.pokepoke.business.pokemon.api.ObservePokemonListUseCase
import com.khangtm.pokepoke.business.pokemon.api.ObservePokemonSummariesUseCase
import com.khangtm.pokepoke.business.pokemon.api.RememberPokemonSummariesUseCase
import com.khangtm.pokepoke.business.pokemon.api.SearchPokemonUseCase
import com.khangtm.pokepoke.business.pokemon.impl.domain.usecase.LoadPokemonPageUseCaseImpl
import com.khangtm.pokepoke.business.pokemon.impl.domain.usecase.ObservePokemonDetailUseCaseImpl
import com.khangtm.pokepoke.business.pokemon.impl.domain.usecase.ObservePokemonListUseCaseImpl
import com.khangtm.pokepoke.business.pokemon.impl.domain.usecase.ObservePokemonSummariesUseCaseImpl
import com.khangtm.pokepoke.business.pokemon.impl.domain.usecase.RememberPokemonSummariesUseCaseImpl
import com.khangtm.pokepoke.business.pokemon.impl.domain.usecase.SearchPokemonUseCaseImpl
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

    @Binds
    abstract fun bindObservePokemonSummaries(impl: ObservePokemonSummariesUseCaseImpl): ObservePokemonSummariesUseCase

    @Binds
    abstract fun bindRememberPokemonSummaries(impl: RememberPokemonSummariesUseCaseImpl): RememberPokemonSummariesUseCase
}
