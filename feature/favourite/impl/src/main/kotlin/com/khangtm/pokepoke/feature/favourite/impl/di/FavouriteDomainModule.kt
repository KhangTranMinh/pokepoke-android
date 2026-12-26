package com.khangtm.pokepoke.feature.favourite.impl.di

import com.khangtm.pokepoke.feature.favourite.api.ObserveIsFavouriteUseCase
import com.khangtm.pokepoke.feature.favourite.api.ToggleFavouriteUseCase
import com.khangtm.pokepoke.feature.favourite.impl.domain.usecase.ClearFavouritesUseCase
import com.khangtm.pokepoke.feature.favourite.impl.domain.usecase.ClearFavouritesUseCaseImpl
import com.khangtm.pokepoke.feature.favourite.impl.domain.usecase.ObserveFavouritePokemonUseCase
import com.khangtm.pokepoke.feature.favourite.impl.domain.usecase.ObserveFavouritePokemonUseCaseImpl
import com.khangtm.pokepoke.feature.favourite.impl.domain.usecase.ObserveIsFavouriteUseCaseImpl
import com.khangtm.pokepoke.feature.favourite.impl.domain.usecase.RefreshFavouritesUseCase
import com.khangtm.pokepoke.feature.favourite.impl.domain.usecase.RefreshFavouritesUseCaseImpl
import com.khangtm.pokepoke.feature.favourite.impl.domain.usecase.RemoveFavouriteUseCase
import com.khangtm.pokepoke.feature.favourite.impl.domain.usecase.RemoveFavouriteUseCaseImpl
import com.khangtm.pokepoke.feature.favourite.impl.domain.usecase.ToggleFavouriteUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class FavouriteDomainModule {
    @Binds
    abstract fun bindObserveFavouritePokemon(impl: ObserveFavouritePokemonUseCaseImpl): ObserveFavouritePokemonUseCase

    @Binds
    abstract fun bindObserveIsFavourite(impl: ObserveIsFavouriteUseCaseImpl): ObserveIsFavouriteUseCase

    @Binds
    abstract fun bindRefreshFavourites(impl: RefreshFavouritesUseCaseImpl): RefreshFavouritesUseCase

    @Binds
    abstract fun bindToggleFavourite(impl: ToggleFavouriteUseCaseImpl): ToggleFavouriteUseCase

    @Binds
    abstract fun bindRemoveFavourite(impl: RemoveFavouriteUseCaseImpl): RemoveFavouriteUseCase

    @Binds
    abstract fun bindClearFavourites(impl: ClearFavouritesUseCaseImpl): ClearFavouritesUseCase
}
