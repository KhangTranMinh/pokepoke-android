package com.khangtm.pokepoke.feature.appearance.impl.di

import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.appearance.api.ObserveAppearanceUseCase
import com.khangtm.pokepoke.feature.appearance.api.ObserveThemeIdUseCase
import com.khangtm.pokepoke.feature.appearance.api.RefreshAppearanceUseCase
import com.khangtm.pokepoke.feature.appearance.impl.data.remote.AppearanceApi
import com.khangtm.pokepoke.feature.appearance.impl.data.repository.AppearanceRepositoryImpl
import com.khangtm.pokepoke.feature.appearance.impl.domain.AppearanceSessionCleaner
import com.khangtm.pokepoke.feature.appearance.impl.domain.repository.AppearanceRepository
import com.khangtm.pokepoke.feature.appearance.impl.domain.usecase.ObserveAppearanceDetailsUseCase
import com.khangtm.pokepoke.feature.appearance.impl.domain.usecase.ObserveAppearanceDetailsUseCaseImpl
import com.khangtm.pokepoke.feature.appearance.impl.domain.usecase.ObserveAppearanceUseCaseImpl
import com.khangtm.pokepoke.feature.appearance.impl.domain.usecase.ObserveThemeIdUseCaseImpl
import com.khangtm.pokepoke.feature.appearance.impl.domain.usecase.RefreshAppearanceUseCaseImpl
import com.khangtm.pokepoke.feature.appearance.impl.domain.usecase.ReloadAppearanceUseCase
import com.khangtm.pokepoke.feature.appearance.impl.domain.usecase.ReloadAppearanceUseCaseImpl
import com.khangtm.pokepoke.feature.appearance.impl.domain.usecase.SaveAppearanceUseCase
import com.khangtm.pokepoke.feature.appearance.impl.domain.usecase.SaveAppearanceUseCaseImpl
import com.khangtm.pokepoke.feature.appearance.impl.navigation.AppearanceEntryInstaller
import com.khangtm.pokepoke.feature.appearance.impl.navigation.AppearanceScreenNameMapper
import com.khangtm.pokepoke.feature.appearance.impl.presentation.sync.AppearanceSyncShellEffect
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import com.khangtm.pokepoke.feature.main.api.ShellEffect
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class AppearanceBindingsModule {

    @Binds
    @Singleton
    abstract fun bindRepository(impl: AppearanceRepositoryImpl): AppearanceRepository

    @Binds
    abstract fun bindObserveDetails(impl: ObserveAppearanceDetailsUseCaseImpl): ObserveAppearanceDetailsUseCase

    @Binds
    abstract fun bindObserve(impl: ObserveAppearanceUseCaseImpl): ObserveAppearanceUseCase

    @Binds
    abstract fun bindRefresh(impl: RefreshAppearanceUseCaseImpl): RefreshAppearanceUseCase

    @Binds
    abstract fun bindObserveThemeId(impl: ObserveThemeIdUseCaseImpl): ObserveThemeIdUseCase

    @Binds
    abstract fun bindReload(impl: ReloadAppearanceUseCaseImpl): ReloadAppearanceUseCase

    @Binds
    abstract fun bindSave(impl: SaveAppearanceUseCaseImpl): SaveAppearanceUseCase

    @Binds
    @IntoSet
    abstract fun bindSessionCleaner(impl: AppearanceSessionCleaner): SessionCleaner
}

@Module
@InstallIn(SingletonComponent::class)
internal object AppearanceProvidesModule {

    @Provides
    fun provideApi(factory: ApiServiceFactory): AppearanceApi = factory.create()

    @Provides
    @IntoSet
    fun provideEntryInstaller(): EntryProviderInstaller = AppearanceEntryInstaller

    @Provides
    @IntoSet
    fun provideShellEffect(): ShellEffect = AppearanceSyncShellEffect

    @Provides
    @IntoSet
    fun provideScreenNameMapper(): ScreenNameMapper = AppearanceScreenNameMapper
}
