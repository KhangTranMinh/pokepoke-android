package com.khangtm.pokepoke.e2e

import com.khangtm.pokepoke.BuildConfig
import com.khangtm.pokepoke.core.deeplink.DeepLinkConfig
import com.khangtm.pokepoke.core.network.BaseUrl
import com.khangtm.pokepoke.di.AppModule
import com.khangtm.pokepoke.feature.crossplatform.api.CrossPlatformConfig
import com.khangtm.pokepoke.feature.push.api.PushConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn

/**
 * Replaces [AppModule] in the end-to-end tests: `@BaseUrl` points at the [BackendServerRule] MockWebServer, so no test
 * touches the real network. The deeplink scheme / host stay the flavor values from `BuildConfig`
 * (docs/design/deeplinks.md §1).
 */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [AppModule::class])
internal object TestAppModule {

    @Provides
    @BaseUrl
    fun provideBaseUrl(): String = BackendServerRule.baseUrl

    @Provides
    fun providePushConfig(): PushConfig = PushConfig(topic = BuildConfig.PUSH_TOPIC)

    /** On in every variant so the same tests run everywhere; the real value is covered by `AppModuleTest`. */
    @Provides
    fun provideCrossPlatformConfig(): CrossPlatformConfig = CrossPlatformConfig(demoEnabled = true)

    @Provides
    fun provideDeepLinkConfig(): DeepLinkConfig =
        DeepLinkConfig(schemes = setOf(BuildConfig.DEEPLINK_SCHEME), hosts = setOf(BuildConfig.DEEPLINK_HOST))
}
