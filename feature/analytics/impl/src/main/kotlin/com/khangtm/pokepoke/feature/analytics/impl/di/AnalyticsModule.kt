package com.khangtm.pokepoke.feature.analytics.impl.di

import android.content.Context
import androidx.lifecycle.ProcessLifecycleOwner
import com.khangtm.pokepoke.core.common.ApplicationScope
import com.khangtm.pokepoke.core.common.IoDispatcher
import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.analytics.api.AnalyticsStarter
import com.khangtm.pokepoke.feature.analytics.api.ObserveTrackingEnabledUseCase
import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.SetTrackingEnabledUseCase
import com.khangtm.pokepoke.feature.analytics.api.TrackEventUseCase
import com.khangtm.pokepoke.feature.analytics.api.UsageSessionIdProvider
import com.khangtm.pokepoke.feature.analytics.impl.data.local.AnalyticsDatabase
import com.khangtm.pokepoke.feature.analytics.impl.data.local.QueuedEventDao
import com.khangtm.pokepoke.feature.analytics.impl.data.local.UsageSessionIdProviderImpl
import com.khangtm.pokepoke.feature.analytics.impl.data.local.buildAnalyticsDatabase
import com.khangtm.pokepoke.feature.analytics.impl.data.remote.EventApi
import com.khangtm.pokepoke.feature.analytics.impl.data.repository.EventRepositoryImpl
import com.khangtm.pokepoke.feature.analytics.impl.data.repository.SharingRepositoryImpl
import com.khangtm.pokepoke.feature.analytics.impl.domain.AnalyticsSessionCleaner
import com.khangtm.pokepoke.feature.analytics.impl.domain.UsageRecorder
import com.khangtm.pokepoke.feature.analytics.impl.domain.repository.EventRepository
import com.khangtm.pokepoke.feature.analytics.impl.domain.repository.SharingRepository
import com.khangtm.pokepoke.feature.analytics.impl.domain.usecase.ObserveTrackingEnabledUseCaseImpl
import com.khangtm.pokepoke.feature.analytics.impl.domain.usecase.SendEventsUseCase
import com.khangtm.pokepoke.feature.analytics.impl.domain.usecase.SendEventsUseCaseImpl
import com.khangtm.pokepoke.feature.analytics.impl.domain.usecase.SetTrackingEnabledUseCaseImpl
import com.khangtm.pokepoke.feature.analytics.impl.domain.usecase.TrackEventUseCaseImpl
import com.khangtm.pokepoke.feature.analytics.impl.domain.usecase.TrackScreenUseCase
import com.khangtm.pokepoke.feature.analytics.impl.domain.usecase.TrackScreenUseCaseImpl
import com.khangtm.pokepoke.feature.analytics.impl.presentation.tracking.ScreenTrackingShellEffect
import com.khangtm.pokepoke.feature.analytics.impl.trigger.AnalyticsStarterImpl
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureStateUseCase
import com.khangtm.pokepoke.feature.main.api.ShellEffect
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dagger.multibindings.Multibinds
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope

@Module
@InstallIn(SingletonComponent::class)
internal abstract class AnalyticsBindingsModule {

    @Binds
    @Singleton
    abstract fun bindEventRepository(impl: EventRepositoryImpl): EventRepository

    @Binds
    @Singleton
    abstract fun bindSharingRepository(impl: SharingRepositoryImpl): SharingRepository

    @Binds
    abstract fun bindSessionId(impl: UsageSessionIdProviderImpl): UsageSessionIdProvider

    @Binds
    abstract fun bindTrackEvent(impl: TrackEventUseCaseImpl): TrackEventUseCase

    @Binds
    abstract fun bindTrackScreen(impl: TrackScreenUseCaseImpl): TrackScreenUseCase

    /** One instance: it holds the "one send at a time" lock. */
    @Binds
    @Singleton
    abstract fun bindSendEvents(impl: SendEventsUseCaseImpl): SendEventsUseCase

    @Binds
    abstract fun bindObserveEnabled(impl: ObserveTrackingEnabledUseCaseImpl): ObserveTrackingEnabledUseCase

    @Binds
    abstract fun bindSetEnabled(impl: SetTrackingEnabledUseCaseImpl): SetTrackingEnabledUseCase

    @Binds
    @IntoSet
    abstract fun bindSessionCleaner(impl: AnalyticsSessionCleaner): SessionCleaner

    /** Contributed by the features that have screens. */
    @Multibinds
    abstract fun screenNameMappers(): Set<ScreenNameMapper>
}

@Module
@InstallIn(SingletonComponent::class)
internal object AnalyticsProvidesModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AnalyticsDatabase = buildAnalyticsDatabase(context)

    @Provides
    fun provideDao(database: AnalyticsDatabase): QueuedEventDao = database.queuedEventDao()

    @Provides
    @Singleton
    fun provideApi(factory: ApiServiceFactory): EventApi = factory.create()

    @Provides
    @IntoSet
    fun provideShellEffect(): ShellEffect = ScreenTrackingShellEffect

    @Provides
    @Singleton
    fun provideStarter(
        recorder: UsageRecorder,
        sendEvents: SendEventsUseCase,
        observeFeatureState: ObserveFeatureStateUseCase,
        @ApplicationScope scope: CoroutineScope,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): AnalyticsStarter = AnalyticsStarterImpl(
        ProcessLifecycleOwner.get().lifecycle, recorder, sendEvents, observeFeatureState, scope, ioDispatcher,
    )
}
