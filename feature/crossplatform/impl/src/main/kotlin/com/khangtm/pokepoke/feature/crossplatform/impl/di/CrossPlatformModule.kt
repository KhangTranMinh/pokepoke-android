package com.khangtm.pokepoke.feature.crossplatform.impl.di

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.crossplatform.impl.data.remote.HostRequestApi
import com.khangtm.pokepoke.feature.crossplatform.impl.data.repository.HostRequestRepositoryImpl
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.repository.HostRequestRepository
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.SendHostRequestUseCase
import com.khangtm.pokepoke.feature.crossplatform.impl.domain.usecase.SendHostRequestUseCaseImpl
import com.khangtm.pokepoke.feature.crossplatform.impl.navigation.CrossPlatformDeepLinkHandler
import com.khangtm.pokepoke.feature.crossplatform.impl.navigation.CollectionDeepLinkHandler
import com.khangtm.pokepoke.feature.crossplatform.impl.navigation.CollectionExploreCard
import com.khangtm.pokepoke.feature.crossplatform.impl.navigation.crossPlatformEntryInstaller
import com.khangtm.pokepoke.feature.crossplatform.impl.navigation.CrossPlatformScreenNameMapper
import com.khangtm.pokepoke.feature.crossplatform.impl.navigation.RewardsDeepLinkHandler
import com.khangtm.pokepoke.feature.crossplatform.impl.navigation.RewardsExploreCard
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection.CollectionPageFactory
import com.khangtm.pokepoke.feature.explore.api.ExploreCard
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class CrossPlatformBindingsModule {

    @Binds
    abstract fun bindRepository(impl: HostRequestRepositoryImpl): HostRequestRepository

    @Binds
    abstract fun bindSendHostRequest(impl: SendHostRequestUseCaseImpl): SendHostRequestUseCase

    @Binds
    @IntoSet
    abstract fun bindDeepLinkHandler(impl: CrossPlatformDeepLinkHandler): DeepLinkHandler
}

@Module
@InstallIn(SingletonComponent::class)
internal object CrossPlatformProvidesModule {

    @Provides
    @Singleton
    fun provideApi(factory: ApiServiceFactory): HostRequestApi = factory.create()

    @Provides
    @IntoSet
    fun provideEntryInstaller(collectionPages: CollectionPageFactory): EntryProviderInstaller =
        crossPlatformEntryInstaller(collectionPages)

    @Provides
    @IntoSet
    fun provideCollectionDeepLinkHandler(): DeepLinkHandler = CollectionDeepLinkHandler

    @Provides
    @IntoSet
    fun provideCollectionExploreCard(): ExploreCard = CollectionExploreCard

    @Provides
    @IntoSet
    fun provideRewardsDeepLinkHandler(): DeepLinkHandler = RewardsDeepLinkHandler

    @Provides
    @IntoSet
    fun provideRewardsExploreCard(): ExploreCard = RewardsExploreCard

    @Provides
    @IntoSet
    fun provideCrossPlatformScreenNameMapper(): ScreenNameMapper = CrossPlatformScreenNameMapper
}
