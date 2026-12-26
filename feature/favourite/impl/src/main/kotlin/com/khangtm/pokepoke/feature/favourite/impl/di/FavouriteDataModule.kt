package com.khangtm.pokepoke.feature.favourite.impl.di

import android.content.Context
import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.favourite.impl.data.local.FavouriteDao
import com.khangtm.pokepoke.feature.favourite.impl.data.local.FavouriteDatabase
import com.khangtm.pokepoke.feature.favourite.impl.data.local.buildFavouriteDatabase
import com.khangtm.pokepoke.feature.favourite.impl.data.remote.FavouriteApi
import com.khangtm.pokepoke.feature.favourite.impl.data.repository.FavouriteRepositoryImpl
import com.khangtm.pokepoke.feature.favourite.impl.domain.repository.FavouriteRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class FavouriteDataModule {

    /** One instance: its lock, shared refresh and session counter only work if every caller uses the same one. */
    @Binds
    @Singleton
    abstract fun bindFavouriteRepository(impl: FavouriteRepositoryImpl): FavouriteRepository

    companion object {
        @Provides
        @Singleton
        fun provideFavouriteDatabase(@ApplicationContext context: Context): FavouriteDatabase =
            buildFavouriteDatabase(context)

        @Provides
        @Singleton
        fun provideFavouriteApi(factory: ApiServiceFactory): FavouriteApi = factory.create()

        @Provides
        fun provideFavouriteDao(database: FavouriteDatabase): FavouriteDao = database.favouriteDao()
    }
}
