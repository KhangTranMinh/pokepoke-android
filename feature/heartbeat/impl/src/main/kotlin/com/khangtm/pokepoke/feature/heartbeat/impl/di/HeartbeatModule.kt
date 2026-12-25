package com.khangtm.pokepoke.feature.heartbeat.impl.di

import android.content.Context
import androidx.lifecycle.ProcessLifecycleOwner
import com.khangtm.pokepoke.core.common.ApplicationScope
import com.khangtm.pokepoke.core.common.IoDispatcher
import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.heartbeat.api.HeartbeatStarter
import com.khangtm.pokepoke.feature.heartbeat.api.InstallationIdProvider
import com.khangtm.pokepoke.feature.heartbeat.impl.data.local.InstallationIdProviderImpl
import com.khangtm.pokepoke.feature.heartbeat.impl.data.remote.HeartbeatApi
import com.khangtm.pokepoke.feature.heartbeat.impl.data.repository.HeartbeatRepositoryImpl
import com.khangtm.pokepoke.feature.heartbeat.impl.domain.repository.HeartbeatRepository
import com.khangtm.pokepoke.feature.heartbeat.impl.domain.usecase.SendHeartbeatUseCase
import com.khangtm.pokepoke.feature.heartbeat.impl.domain.usecase.SendHeartbeatUseCaseImpl
import com.khangtm.pokepoke.feature.heartbeat.impl.trigger.HeartbeatStarterImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope

@Module
@InstallIn(SingletonComponent::class)
internal abstract class HeartbeatBindingsModule {

    @Binds
    abstract fun bindRepository(impl: HeartbeatRepositoryImpl): HeartbeatRepository

    @Binds
    @Singleton
    abstract fun bindInstallationId(impl: InstallationIdProviderImpl): InstallationIdProvider

    @Binds
    abstract fun bindSendHeartbeat(impl: SendHeartbeatUseCaseImpl): SendHeartbeatUseCase
}

@Module
@InstallIn(SingletonComponent::class)
internal object HeartbeatProvidesModule {

    @Provides
    @Singleton
    fun provideApi(factory: ApiServiceFactory): HeartbeatApi = factory.create()

    @Provides
    @Singleton
    fun provideStarter(
        @ApplicationContext context: Context,
        observeAuthState: ObserveAuthStateUseCase,
        sendHeartbeat: SendHeartbeatUseCase,
        @ApplicationScope scope: CoroutineScope,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): HeartbeatStarter = HeartbeatStarterImpl(
        context, ProcessLifecycleOwner.get().lifecycle, observeAuthState, sendHeartbeat, scope, ioDispatcher,
    )
}
