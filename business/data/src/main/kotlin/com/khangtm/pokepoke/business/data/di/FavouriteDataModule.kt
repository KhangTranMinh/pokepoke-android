package com.khangtm.pokepoke.business.data.di

import android.content.Context
import com.khangtm.pokepoke.business.data.favourite.local.FavouriteDao
import com.khangtm.pokepoke.business.data.favourite.local.FavouriteDatabase
import com.khangtm.pokepoke.business.data.favourite.local.buildFavouriteDatabase
import com.khangtm.pokepoke.business.data.favourite.remote.FavouriteApi
import com.khangtm.pokepoke.business.data.favourite.repository.FavouriteRepositoryImpl
import com.khangtm.pokepoke.business.domain.favourite.repository.FavouriteRepository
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
