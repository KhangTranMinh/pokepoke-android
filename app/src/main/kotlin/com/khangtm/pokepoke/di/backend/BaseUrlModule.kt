package com.khangtm.pokepoke.di.backend

import com.khangtm.pokepoke.BuildConfig
import com.khangtm.pokepoke.core.network.BaseUrl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object BaseUrlModule {

    /** Per flavor, from `configs/env/config.toml` (docs/design/build.md §4b). */
    @Provides
    @BaseUrl
    fun provideBaseUrl(): String = BuildConfig.BASE_URL
}
