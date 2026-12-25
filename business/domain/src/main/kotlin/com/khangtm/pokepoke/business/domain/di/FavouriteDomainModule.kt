package com.khangtm.pokepoke.business.domain.di

import com.khangtm.pokepoke.business.domain.favourite.usecase.ClearFavouritesUseCase
import com.khangtm.pokepoke.business.domain.favourite.usecase.ClearFavouritesUseCaseImpl
import com.khangtm.pokepoke.business.domain.favourite.usecase.ObserveFavouritePokemonUseCase
import com.khangtm.pokepoke.business.domain.favourite.usecase.ObserveFavouritePokemonUseCaseImpl
import com.khangtm.pokepoke.business.domain.favourite.usecase.ObserveIsFavouriteUseCase
import com.khangtm.pokepoke.business.domain.favourite.usecase.ObserveIsFavouriteUseCaseImpl
import com.khangtm.pokepoke.business.domain.favourite.usecase.RefreshFavouritesUseCase
import com.khangtm.pokepoke.business.domain.favourite.usecase.RefreshFavouritesUseCaseImpl
import com.khangtm.pokepoke.business.domain.favourite.usecase.RemoveFavouriteUseCase
import com.khangtm.pokepoke.business.domain.favourite.usecase.RemoveFavouriteUseCaseImpl
import com.khangtm.pokepoke.business.domain.favourite.usecase.ToggleFavouriteUseCase
import com.khangtm.pokepoke.business.domain.favourite.usecase.ToggleFavouriteUseCaseImpl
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
