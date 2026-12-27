package com.khangtm.pokepoke.feature.shop.impl.di

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import com.khangtm.pokepoke.feature.main.api.ShellEffect
import com.khangtm.pokepoke.feature.credit.api.CreditTopUp
import com.khangtm.pokepoke.feature.shop.api.ObserveKnownPlanTierUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ObserveKnownPlanTierUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.presentation.topup.TopUpRoute
import com.khangtm.pokepoke.feature.shop.api.GetPlanTierUseCase
import com.khangtm.pokepoke.feature.shop.api.ObservePlanChangesUseCase
import com.khangtm.pokepoke.feature.shop.impl.data.remote.ShopApi
import com.khangtm.pokepoke.feature.shop.impl.data.remote.SubscriptionApi
import com.khangtm.pokepoke.feature.shop.impl.data.remote.TransactionApi
import com.khangtm.pokepoke.feature.shop.impl.data.repository.ShopRepositoryImpl
import com.khangtm.pokepoke.feature.shop.impl.data.repository.SubscriptionRepositoryImpl
import com.khangtm.pokepoke.feature.shop.impl.data.repository.TransactionRepositoryImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.ShopSessionCleaner
import com.khangtm.pokepoke.feature.shop.impl.domain.repository.ShopRepository
import com.khangtm.pokepoke.feature.shop.impl.domain.repository.SubscriptionRepository
import com.khangtm.pokepoke.feature.shop.impl.domain.repository.TransactionRepository
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.CancelSubscriptionUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.CancelSubscriptionUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ChangePlanUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ChangePlanUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.CheckPaymentUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.CheckPaymentUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.DismissPaymentResultUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.DismissPaymentResultUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.FollowPlanDeadlineUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.FollowPlanDeadlineUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.GetCreditPacksUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.GetCreditPacksUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.GetPlanTierUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.GetPlansUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.GetPlansUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.GetTransactionsUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.GetTransactionsUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ObservePaymentProgressUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ObservePaymentProgressUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ObservePlanChangesUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ObserveSubscriptionUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ObserveSubscriptionUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.RefreshSubscriptionUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.RefreshSubscriptionUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ResumeSubscriptionUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ResumeSubscriptionUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.StartPaymentUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.StartPaymentUseCaseImpl
import com.khangtm.pokepoke.feature.shop.impl.navigation.ShopDeepLinkHandler
import com.khangtm.pokepoke.feature.shop.impl.navigation.ShopEntryInstaller
import com.khangtm.pokepoke.feature.shop.impl.navigation.ShopScreenNameMapper
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.PendingPaymentShellEffect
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
    @Singleton
    abstract fun bindSubscriptionRepository(impl: SubscriptionRepositoryImpl): SubscriptionRepository

    @Binds
    abstract fun bindTransactionRepository(impl: TransactionRepositoryImpl): TransactionRepository

    @Binds
    abstract fun bindGetTransactions(impl: GetTransactionsUseCaseImpl): GetTransactionsUseCase

    @Binds
    abstract fun bindObserveKnownPlanTier(impl: ObserveKnownPlanTierUseCaseImpl): ObserveKnownPlanTierUseCase

    @Binds
    abstract fun bindGetPlanTier(impl: GetPlanTierUseCaseImpl): GetPlanTierUseCase

    @Binds
    abstract fun bindObservePlanChanges(impl: ObservePlanChangesUseCaseImpl): ObservePlanChangesUseCase

    @Binds
    abstract fun bindGetPlans(impl: GetPlansUseCaseImpl): GetPlansUseCase

    @Binds
    abstract fun bindObserveSubscription(impl: ObserveSubscriptionUseCaseImpl): ObserveSubscriptionUseCase

    @Binds
    abstract fun bindRefreshSubscription(impl: RefreshSubscriptionUseCaseImpl): RefreshSubscriptionUseCase

    @Binds
    abstract fun bindCancelSubscription(impl: CancelSubscriptionUseCaseImpl): CancelSubscriptionUseCase

    @Binds
    abstract fun bindResumeSubscription(impl: ResumeSubscriptionUseCaseImpl): ResumeSubscriptionUseCase

    @Binds
    abstract fun bindChangePlan(impl: ChangePlanUseCaseImpl): ChangePlanUseCase

    @Binds
    abstract fun bindFollowPlanDeadline(impl: FollowPlanDeadlineUseCaseImpl): FollowPlanDeadlineUseCase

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
    fun provideSubscriptionApi(factory: ApiServiceFactory): SubscriptionApi = factory.create()

    @Provides
    fun provideTransactionApi(factory: ApiServiceFactory): TransactionApi = factory.create()

    @Provides
    fun provideCreditTopUp(): CreditTopUp = TopUpRoute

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
