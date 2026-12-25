package com.khangtm.pokepoke.core.network.di

import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.AppInterceptors
import com.khangtm.pokepoke.core.network.BaseUrl
import com.khangtm.pokepoke.core.network.NetworkMocks
import com.khangtm.pokepoke.core.network.NetworkObservers
import com.khangtm.pokepoke.core.network.ApiServiceFactoryImpl
import com.khangtm.pokepoke.core.network.createJson
import com.khangtm.pokepoke.core.network.createOkHttpClient
import com.khangtm.pokepoke.core.network.createRetrofit
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class NetworkModule {

    @Binds
    abstract fun bindApiServiceFactory(impl: ApiServiceFactoryImpl): ApiServiceFactory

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
        fun provideRetrofit(@BaseUrl baseUrl: String, client: OkHttpClient, json: Json): Retrofit =
            createRetrofit(baseUrl, client, json)
    }
}
