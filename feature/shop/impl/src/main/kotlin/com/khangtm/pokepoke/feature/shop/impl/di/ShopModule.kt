package com.khangtm.pokepoke.feature.shop.impl.di

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import com.khangtm.pokepoke.feature.main.api.ShellEffect
import com.khangtm.pokepoke.feature.shop.impl.data.remote.ShopApi
import com.khangtm.pokepoke.feature.shop.impl.data.repository.ShopRepositoryImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.ShopSessionCleaner
import com.khangtm.pokepoke.feature.shop.impl.domain.repository.ShopRepository
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.CheckPaymentUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.CheckPaymentUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.DismissPaymentResultUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.DismissPaymentResultUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.GetCreditPacksUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.GetCreditPacksUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ObservePaymentProgressUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ObservePaymentProgressUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.StartPaymentUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.StartPaymentUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.navigation.ShopDeepLinkHandler
import com.khangtm.pokepoke.feature.shop.impl.navigation.ShopEntryInstaller
import com.khangtm.pokepoke.feature.shop.impl.navigation.ShopScreenNameMapper
import com.khangtm.pokepoke.feature.shop.impl.presentation.PendingPaymentShellEffect
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class ShopBindingsModule {

    @Binds
    @Singleton
    abstract fun bindRepository(impl: ShopRepositoryImpl): ShopRepository

    @Binds
    abstract fun bindGetPacks(impl: GetCreditPacksUseCaseImpl): GetCreditPacksUseCase

    @Binds
    abstract fun bindStart(impl: StartPaymentUseCaseImpl): StartPaymentUseCase

    @Binds
    abstract fun bindCheck(impl: CheckPaymentUseCaseImpl): CheckPaymentUseCase

    @Binds
    abstract fun bindObserveProgress(impl: ObservePaymentProgressUseCaseImpl): ObservePaymentProgressUseCase

    @Binds
    abstract fun bindDismissResult(impl: DismissPaymentResultUseCaseImpl): DismissPaymentResultUseCase

    @Binds
    @IntoSet
    abstract fun bindSessionCleaner(impl: ShopSessionCleaner): SessionCleaner
}

@Module
@InstallIn(SingletonComponent::class)
internal object ShopProvidesModule {

    @Provides
    fun provideApi(factory: ApiServiceFactory): ShopApi = factory.create()

    @Provides
    @IntoSet
    fun provideEntryInstaller(): EntryProviderInstaller = ShopEntryInstaller

    @Provides
    @IntoSet
    fun provideDeepLinkHandler(): DeepLinkHandler = ShopDeepLinkHandler

    @Provides
    @IntoSet
    fun provideScreenNameMapper(): ScreenNameMapper = ShopScreenNameMapper

    @Provides
    @IntoSet
    fun provideShellEffect(): ShellEffect = PendingPaymentShellEffect
}
