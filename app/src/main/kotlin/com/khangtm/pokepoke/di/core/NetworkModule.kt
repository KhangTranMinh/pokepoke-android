package com.khangtm.pokepoke.di.core

import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.AppInterceptors
import com.khangtm.pokepoke.core.network.BaseUrl
import com.khangtm.pokepoke.core.network.NetworkMocks
import com.khangtm.pokepoke.core.network.NetworkObservers
import com.khangtm.pokepoke.core.network.createJson
import com.khangtm.pokepoke.core.network.createOkHttpClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient

/** `:core:network`: one `Json` and one client per app. */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class NetworkModule {

    /** Empty by default; other modules contribute with `@IntoSet`. */
    @Multibinds
    @AppInterceptors
    abstract fun interceptors(): Set<Interceptor>

    /** Empty by default; `:debugtool` (dev / qa / stg only) contributes with `@IntoSet`. */
    @Multibinds
    @NetworkObservers
    abstract fun observers(): Set<Interceptor>

    /** Empty by default (always in prod); `:debugtool` contributes the mock API with `@IntoSet`. */
    @Multibinds
    @NetworkMocks
    abstract fun mocks(): Set<Interceptor>

    companion object {

        @Provides
        @Singleton
        fun provideJson(): Json = createJson()

        @Provides
        @Singleton
        fun provideOkHttpClient(
            @AppInterceptors interceptors: Set<@JvmSuppressWildcards Interceptor>,
            @NetworkObservers observers: Set<@JvmSuppressWildcards Interceptor>,
            @NetworkMocks mocks: Set<@JvmSuppressWildcards Interceptor>,
        ): OkHttpClient = createOkHttpClient(interceptors, observers, mocks)

        @Provides
        @Singleton
        fun provideApiServiceFactory(@BaseUrl baseUrl: String, client: OkHttpClient, json: Json): ApiServiceFactory =
            ApiServiceFactory(baseUrl, client, json)
    }
}
