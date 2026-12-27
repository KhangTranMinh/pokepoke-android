package com.khangtm.pokepoke.feature.inapp.impl.di

import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.inapp.api.InAppPendingSignal
import com.khangtm.pokepoke.feature.inapp.impl.data.remote.InAppApi
import com.khangtm.pokepoke.feature.inapp.impl.data.repository.InAppImageRepositoryImpl
import com.khangtm.pokepoke.feature.inapp.impl.data.repository.InAppPendingRepositoryImpl
import com.khangtm.pokepoke.feature.inapp.impl.data.repository.InAppRepositoryImpl
import com.khangtm.pokepoke.feature.inapp.impl.domain.repository.InAppImageRepository
import com.khangtm.pokepoke.feature.inapp.impl.domain.repository.InAppPendingRepository
import com.khangtm.pokepoke.feature.inapp.impl.domain.repository.InAppRepository
import com.khangtm.pokepoke.feature.inapp.impl.presentation.InAppShellCover
import com.khangtm.pokepoke.feature.main.api.ShellCover
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal abstract class InAppBindingsModule {

    @Binds
    abstract fun bindRepository(impl: InAppRepositoryImpl): InAppRepository

    @Binds
    abstract fun bindImages(impl: InAppImageRepositoryImpl): InAppImageRepository

    @Binds
    abstract fun bindPending(impl: InAppPendingRepositoryImpl): InAppPendingRepository

    @Binds
    abstract fun bindPendingSignal(impl: InAppPendingRepositoryImpl): InAppPendingSignal
}

@Module
@InstallIn(SingletonComponent::class)
internal object InAppProvidesModule {

    @Provides
    fun provideApi(factory: ApiServiceFactory): InAppApi = factory.create()

    @Provides
    @IntoSet
    fun provideShellCover(): ShellCover = InAppShellCover
}
