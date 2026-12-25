package com.khangtm.pokepoke.feature.details.impl.di

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.details.impl.navigation.DetailsDeepLinkHandler
import com.khangtm.pokepoke.feature.details.impl.navigation.DetailsEntryInstaller
import com.khangtm.pokepoke.feature.details.impl.navigation.DetailsScreenNameMapper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal object DetailsNavigationModule {

    @Provides
    @IntoSet
    fun provideEntryInstaller(): EntryProviderInstaller = DetailsEntryInstaller

    @Provides
    @IntoSet
    fun provideDeepLinkHandler(): DeepLinkHandler = DetailsDeepLinkHandler

    @Provides
    @IntoSet
    fun provideDetailsScreenNameMapper(): ScreenNameMapper = DetailsScreenNameMapper
}
