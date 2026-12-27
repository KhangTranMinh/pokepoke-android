package com.khangtm.pokepoke.di.push

import com.khangtm.pokepoke.BuildConfig
import com.khangtm.pokepoke.feature.pushnotification.api.PushNotificationConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object PushConfigModule {

    /** FCM topic of the flavor from `configs/env/config.toml` (backend docs/api.md §10.1). */
    @Provides
    fun providePushNotificationConfig(): PushNotificationConfig = PushNotificationConfig(topic = BuildConfig.PUSH_TOPIC)
}
