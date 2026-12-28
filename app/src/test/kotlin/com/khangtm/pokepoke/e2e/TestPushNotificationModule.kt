package com.khangtm.pokepoke.e2e

import com.khangtm.pokepoke.feature.pushnotification.api.PushTokenSource
import com.khangtm.pokepoke.feature.pushnotification.api.PushNotificationTopicSubscriber
import com.khangtm.pokepoke.feature.pushnotification.impl.di.PushNotificationTopicModule
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

/** Replaces the Firebase subscriber: no test talks to FCM. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [PushNotificationTopicModule::class])
internal object TestPushNotificationModule {

    @Provides
    @Singleton
    fun provideSubscriber(): FakePushNotificationTopicSubscriber = FakePushNotificationTopicSubscriber()

    @Provides
    fun provideSubscriberInterface(fake: FakePushNotificationTopicSubscriber): PushNotificationTopicSubscriber = fake

    @Provides
    @Singleton
    fun provideTokens(): FakePushTokenSource = FakePushTokenSource()

    @Provides
    fun provideTokenSource(fake: FakePushTokenSource): PushTokenSource = fake
}

internal class FakePushNotificationTopicSubscriber : PushNotificationTopicSubscriber {
    var subscribeCalls = 0
        private set

    override fun subscribe() {
        subscribeCalls++
    }
}

internal class FakePushTokenSource : PushTokenSource {
    @Volatile
    var token: String? = "fcm-token-1"

    override suspend fun current(): String? = token
}
