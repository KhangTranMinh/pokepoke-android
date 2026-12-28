package com.khangtm.pokepoke.e2e

import com.khangtm.pokepoke.BuildConfig
import com.khangtm.pokepoke.core.deeplink.DeepLinkConfig
import com.khangtm.pokepoke.core.network.BaseUrl
import com.khangtm.pokepoke.di.backend.BaseUrlModule
import com.khangtm.pokepoke.di.config.AppConfigModule
import com.khangtm.pokepoke.di.push.PushConfigModule
import com.khangtm.pokepoke.feature.crossplatform.impl.di.ShowPageBadge
import com.khangtm.pokepoke.feature.pushnotification.api.PushNotificationConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn

/**
 * Replaces the flavor config modules in the end-to-end tests: `@BaseUrl` points at the [BackendServerRule] MockWebServer, so no test
 * touches the real network. The deeplink scheme / host stay the flavor values from `BuildConfig`
 * (docs/design/deeplinks.md §1).
 */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [AppConfigModule::class, BaseUrlModule::class, PushConfigModule::class])
internal object TestAppModule {

    @Provides
    @BaseUrl
    fun provideBaseUrl(): String = BackendServerRule.baseUrl

    @Provides
    fun providePushNotificationConfig(): PushNotificationConfig = PushNotificationConfig(topic = BuildConfig.PUSH_TOPIC)

    @Provides
    @ShowPageBadge
    fun provideShowPageBadge(): Boolean = BuildConfig.PAGE_BADGE_ENABLED

    @Provides
    fun provideDeepLinkConfig(): DeepLinkConfig =
        DeepLinkConfig(schemes = setOf(BuildConfig.DEEPLINK_SCHEME), hosts = setOf(BuildConfig.DEEPLINK_HOST))
}
