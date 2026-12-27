package com.khangtm.pokepoke.feature.credit.impl.di

import com.khangtm.pokepoke.feature.credit.api.CreditTopUp
import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import com.khangtm.pokepoke.feature.credit.api.ObserveCreditBalanceUseCase
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.credit.api.UpdateCreditBalanceUseCase
import com.khangtm.pokepoke.feature.credit.impl.data.remote.CreditApi
import com.khangtm.pokepoke.feature.credit.impl.data.repository.CreditRepositoryImpl
import com.khangtm.pokepoke.feature.credit.impl.domain.CreditSessionCleaner
import com.khangtm.pokepoke.feature.credit.impl.domain.repository.CreditRepository
import com.khangtm.pokepoke.feature.credit.impl.domain.usecase.GetCreditEntriesUseCase
import com.khangtm.pokepoke.feature.credit.impl.domain.usecase.GetCreditEntriesUseCaseImpl
import com.khangtm.pokepoke.feature.credit.impl.domain.usecase.ObserveCreditBalanceUseCaseImpl
import com.khangtm.pokepoke.feature.credit.impl.domain.usecase.RefreshCreditUseCaseImpl
import com.khangtm.pokepoke.feature.credit.impl.domain.usecase.UpdateCreditBalanceUseCaseImpl
import com.khangtm.pokepoke.feature.credit.impl.navigation.CreditDeepLinkHandler
import com.khangtm.pokepoke.feature.credit.impl.navigation.creditEntryInstaller
import com.khangtm.pokepoke.feature.credit.impl.navigation.CreditScreenNameMapper
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class CreditBindingsModule {

    @Binds
    @Singleton
    abstract fun bindRepository(impl: CreditRepositoryImpl): CreditRepository

    @Binds
    abstract fun bindObserveBalance(impl: ObserveCreditBalanceUseCaseImpl): ObserveCreditBalanceUseCase

    @Binds
    abstract fun bindRefresh(impl: RefreshCreditUseCaseImpl): RefreshCreditUseCase

    @Binds
    abstract fun bindUpdate(impl: UpdateCreditBalanceUseCaseImpl): UpdateCreditBalanceUseCase

    @Binds
    abstract fun bindGetEntries(impl: GetCreditEntriesUseCaseImpl): GetCreditEntriesUseCase

    @Binds
    @IntoSet
    abstract fun bindSessionCleaner(impl: CreditSessionCleaner): SessionCleaner
}

@Module
@InstallIn(SingletonComponent::class)
internal object CreditProvidesModule {

    @Provides
    @Singleton
    fun provideApi(factory: ApiServiceFactory): CreditApi = factory.create()

    @Provides
    @IntoSet
    fun provideEntryInstaller(topUp: CreditTopUp): EntryProviderInstaller = creditEntryInstaller(topUp)

    @Provides
    @IntoSet
    fun provideDeepLinkHandler(): DeepLinkHandler = CreditDeepLinkHandler

    @Provides
    @IntoSet
    fun provideCreditScreenNameMapper(): ScreenNameMapper = CreditScreenNameMapper
}
