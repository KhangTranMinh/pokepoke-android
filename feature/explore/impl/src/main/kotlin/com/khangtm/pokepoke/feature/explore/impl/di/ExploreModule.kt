package com.khangtm.pokepoke.feature.explore.impl.di

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.core.navigation.NavigationInterceptor
import com.khangtm.pokepoke.core.navigation.TopLevelDestination
import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.explore.api.ExploreCard
import com.khangtm.pokepoke.feature.explore.impl.domain.usecase.ObserveExploreCardsUseCase
import com.khangtm.pokepoke.feature.explore.impl.domain.usecase.ObserveExploreCardsUseCaseImpl
import com.khangtm.pokepoke.feature.explore.impl.navigation.ExploreDeepLinkHandler
import com.khangtm.pokepoke.feature.explore.impl.navigation.ExploreEntryInstaller
import com.khangtm.pokepoke.feature.explore.impl.navigation.ExploreNavigationInterceptor
import com.khangtm.pokepoke.feature.explore.impl.navigation.ExploreScreenNameMapper
import com.khangtm.pokepoke.feature.explore.impl.navigation.ExploreTopLevelDestination
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dagger.multibindings.Multibinds

@Module
@InstallIn(SingletonComponent::class)
internal abstract class ExploreBindingsModule {

    /** Empty while no feature contributes a card. */
    @Multibinds
    abstract fun cards(): Set<ExploreCard>

    @Binds
    abstract fun bindObserveCards(impl: ObserveExploreCardsUseCaseImpl): ObserveExploreCardsUseCase

    @Binds
    @IntoSet
    abstract fun bindTopLevelDestination(impl: ExploreTopLevelDestination): TopLevelDestination

    @Binds
    @IntoSet
    abstract fun bindNavigationInterceptor(impl: ExploreNavigationInterceptor): NavigationInterceptor
}

@Module
@InstallIn(SingletonComponent::class)
internal object ExploreProvidesModule {

    @Provides
    @IntoSet
    fun provideEntryInstaller(): EntryProviderInstaller = ExploreEntryInstaller

    @Provides
    @IntoSet
    fun provideDeepLinkHandler(): DeepLinkHandler = ExploreDeepLinkHandler

    @Provides
    @IntoSet
    fun provideExploreScreenNameMapper(): ScreenNameMapper = ExploreScreenNameMapper
}
