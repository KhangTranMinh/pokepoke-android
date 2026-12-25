package com.khangtm.pokepoke.feature.appupdate.impl.di

import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.AppInterceptors
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.appupdate.impl.data.remote.AppConfigApi
import com.khangtm.pokepoke.feature.appupdate.impl.data.repository.AppUpdateRepositoryImpl
import com.khangtm.pokepoke.feature.appupdate.impl.domain.repository.AppUpdateRepository
import com.khangtm.pokepoke.feature.appupdate.impl.domain.usecase.DismissAppUpdateUseCase
import com.khangtm.pokepoke.feature.appupdate.impl.domain.usecase.DismissAppUpdateUseCaseImpl
import com.khangtm.pokepoke.feature.appupdate.impl.domain.usecase.ObserveAppUpdateStatusUseCase
import com.khangtm.pokepoke.feature.appupdate.impl.domain.usecase.ObserveAppUpdateStatusUseCaseImpl
import com.khangtm.pokepoke.feature.appupdate.impl.domain.usecase.RefreshAppConfigUseCase
import com.khangtm.pokepoke.feature.appupdate.impl.domain.usecase.RefreshAppConfigUseCaseImpl
import com.khangtm.pokepoke.feature.appupdate.impl.network.UpdateRequiredInterceptor
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton
import okhttp3.Interceptor

@Module
@InstallIn(SingletonComponent::class)
internal abstract class AppUpdateBindingsModule {

    @Binds
    abstract fun bindRepository(impl: AppUpdateRepositoryImpl): AppUpdateRepository

    @Binds
    abstract fun bindObserveStatus(impl: ObserveAppUpdateStatusUseCaseImpl): ObserveAppUpdateStatusUseCase

    @Binds
    abstract fun bindRefreshConfig(impl: RefreshAppConfigUseCaseImpl): RefreshAppConfigUseCase

    @Binds
    abstract fun bindDismiss(impl: DismissAppUpdateUseCaseImpl): DismissAppUpdateUseCase

    /** Watches every backend response for `426 update_required`. */
    @Binds
    @IntoSet
    @AppInterceptors
    abstract fun bindInterceptor(impl: UpdateRequiredInterceptor): Interceptor
}

@Module
@InstallIn(SingletonComponent::class)
internal object AppUpdateProvidesModule {

    @Provides
    @Singleton
    fun provideApi(factory: ApiServiceFactory): AppConfigApi = factory.create()
}
