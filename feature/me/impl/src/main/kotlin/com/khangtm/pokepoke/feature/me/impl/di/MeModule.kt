package com.khangtm.pokepoke.feature.me.impl.di

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.core.navigation.TopLevelDestination
import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.me.impl.domain.AppLocaleController
import com.khangtm.pokepoke.feature.me.impl.domain.usecase.GetAppLanguageUseCase
import com.khangtm.pokepoke.feature.me.impl.domain.usecase.GetAppLanguageUseCaseImpl
import com.khangtm.pokepoke.feature.me.impl.domain.usecase.GetAppVersionUseCase
import com.khangtm.pokepoke.feature.me.impl.domain.usecase.GetAppVersionUseCaseImpl
import com.khangtm.pokepoke.feature.me.impl.domain.usecase.SetAppLanguageUseCase
import com.khangtm.pokepoke.feature.me.impl.domain.usecase.SetAppLanguageUseCaseImpl
import com.khangtm.pokepoke.feature.me.impl.locale.AppCompatLocaleController
import com.khangtm.pokepoke.feature.me.impl.navigation.MeDeepLinkHandler
import com.khangtm.pokepoke.feature.me.impl.navigation.MeEntryInstaller
import com.khangtm.pokepoke.feature.me.impl.navigation.MeScreenNameMapper
import com.khangtm.pokepoke.feature.me.impl.navigation.MeTopLevelDestination
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal abstract class MeBindingsModule {

    @Binds
    abstract fun bindLocaleController(impl: AppCompatLocaleController): AppLocaleController

    @Binds
    abstract fun bindGetAppLanguage(impl: GetAppLanguageUseCaseImpl): GetAppLanguageUseCase

    @Binds
    abstract fun bindSetAppLanguage(impl: SetAppLanguageUseCaseImpl): SetAppLanguageUseCase

    @Binds
    abstract fun bindGetAppVersion(impl: GetAppVersionUseCaseImpl): GetAppVersionUseCase
}

@Module
@InstallIn(SingletonComponent::class)
internal object MeNavigationModule {

    @Provides
    @IntoSet
    fun provideEntryInstaller(): EntryProviderInstaller = MeEntryInstaller

    @Provides
    @IntoSet
    fun provideTopLevelDestination(): TopLevelDestination = MeTopLevelDestination

    @Provides
    @IntoSet
    fun provideDeepLinkHandler(): DeepLinkHandler = MeDeepLinkHandler

    @Provides
    @IntoSet
    fun provideMeScreenNameMapper(): ScreenNameMapper = MeScreenNameMapper
}
