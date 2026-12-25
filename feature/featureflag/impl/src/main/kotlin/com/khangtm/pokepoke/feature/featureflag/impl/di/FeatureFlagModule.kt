package com.khangtm.pokepoke.feature.featureflag.impl.di

import androidx.lifecycle.ProcessLifecycleOwner
import com.khangtm.pokepoke.core.common.ApplicationScope
import com.khangtm.pokepoke.core.common.IoDispatcher
import com.khangtm.pokepoke.core.navigation.NavigationInterceptor
import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.AppInterceptors
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.featureflag.api.FeatureFlagStarter
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureStateUseCase
import com.khangtm.pokepoke.feature.featureflag.api.RefreshFeaturesUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.data.FeatureApi
import com.khangtm.pokepoke.feature.featureflag.impl.data.FeatureFlagRepositoryImpl
import com.khangtm.pokepoke.feature.featureflag.impl.domain.CheckFeatureAccessUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.CheckFeatureAccessUseCaseImpl
import com.khangtm.pokepoke.feature.featureflag.impl.domain.ConsumeFeaturePausedUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.ConsumeFeaturePausedUseCaseImpl
import com.khangtm.pokepoke.feature.featureflag.impl.domain.DisableFeatureUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.DisableFeatureUseCaseImpl
import com.khangtm.pokepoke.feature.featureflag.impl.domain.FeatureFlagRepository
import com.khangtm.pokepoke.feature.featureflag.impl.domain.ObserveFeatureEnabledUseCaseImpl
import com.khangtm.pokepoke.feature.featureflag.impl.domain.ObserveFeatureStateUseCaseImpl
import com.khangtm.pokepoke.feature.featureflag.impl.domain.ObserveFeaturePausedUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.ObserveFeaturePausedUseCaseImpl
import com.khangtm.pokepoke.feature.featureflag.impl.domain.RefreshFeaturesUseCaseImpl
import com.khangtm.pokepoke.feature.featureflag.impl.domain.RefreshStaleFeaturesUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.RefreshStaleFeaturesUseCaseImpl
import com.khangtm.pokepoke.feature.featureflag.impl.domain.ReportFeaturePausedUseCase
import com.khangtm.pokepoke.feature.featureflag.impl.domain.ReportFeaturePausedUseCaseImpl
import com.khangtm.pokepoke.feature.featureflag.impl.navigation.FeatureNavigationInterceptor
import com.khangtm.pokepoke.feature.featureflag.impl.network.FeatureDisabledInterceptor
import com.khangtm.pokepoke.feature.featureflag.impl.presentation.FeatureGateShellEffect
import com.khangtm.pokepoke.feature.featureflag.impl.trigger.FeatureFlagStarterImpl
import com.khangtm.pokepoke.feature.main.api.ShellEffect
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import okhttp3.Interceptor

@Module
@InstallIn(SingletonComponent::class)
internal abstract class FeatureFlagBindingsModule {

    @Binds
    @Singleton
    abstract fun bindRepository(impl: FeatureFlagRepositoryImpl): FeatureFlagRepository

    @Binds
    abstract fun bindObserveEnabled(impl: ObserveFeatureEnabledUseCaseImpl): ObserveFeatureEnabledUseCase

    @Binds
    abstract fun bindObserveState(impl: ObserveFeatureStateUseCaseImpl): ObserveFeatureStateUseCase

    @Binds
    abstract fun bindRefresh(impl: RefreshFeaturesUseCaseImpl): RefreshFeaturesUseCase

    @Binds
    abstract fun bindRefreshStale(impl: RefreshStaleFeaturesUseCaseImpl): RefreshStaleFeaturesUseCase

    @Binds
    abstract fun bindCheckAccess(impl: CheckFeatureAccessUseCaseImpl): CheckFeatureAccessUseCase

    @Binds
    abstract fun bindDisable(impl: DisableFeatureUseCaseImpl): DisableFeatureUseCase

    @Binds
    abstract fun bindReportPaused(impl: ReportFeaturePausedUseCaseImpl): ReportFeaturePausedUseCase

    @Binds
    abstract fun bindObservePaused(impl: ObserveFeaturePausedUseCaseImpl): ObserveFeaturePausedUseCase

    @Binds
    abstract fun bindConsumePaused(impl: ConsumeFeaturePausedUseCaseImpl): ConsumeFeaturePausedUseCase

    @Binds
    @IntoSet
    abstract fun bindNavigationInterceptor(impl: FeatureNavigationInterceptor): NavigationInterceptor

    /** Watches every backend response for `403 feature_disabled`. */
    @Binds
    @IntoSet
    @AppInterceptors
    abstract fun bindDisabledInterceptor(impl: FeatureDisabledInterceptor): Interceptor
}

@Module
@InstallIn(SingletonComponent::class)
internal object FeatureFlagProvidesModule {

    @Provides
    @Singleton
    fun provideApi(factory: ApiServiceFactory): FeatureApi = factory.create()

    @Provides
    @IntoSet
    fun provideShellEffect(): ShellEffect = FeatureGateShellEffect

    @Provides
    @Singleton
    fun provideStarter(
        observeAuthState: ObserveAuthStateUseCase,
        refreshFeatures: RefreshFeaturesUseCase,
        refreshStaleFeatures: RefreshStaleFeaturesUseCase,
        @ApplicationScope scope: CoroutineScope,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): FeatureFlagStarter = FeatureFlagStarterImpl(
        ProcessLifecycleOwner.get().lifecycle, observeAuthState, refreshFeatures, refreshStaleFeatures, scope, ioDispatcher,
    )
}
