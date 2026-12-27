package com.khangtm.pokepoke.feature.pushnotification.impl.di

import android.content.Context
import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.auth.api.BeforeLogoutAction
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import com.khangtm.pokepoke.feature.auth.api.SessionInitializer
import com.khangtm.pokepoke.feature.main.api.ShellEffect
import com.khangtm.pokepoke.feature.pushnotification.api.PushNotificationConfig
import com.khangtm.pokepoke.feature.pushnotification.api.PushTokenSource
import com.khangtm.pokepoke.feature.pushnotification.api.PushNotificationTopicSubscriber
import com.khangtm.pokepoke.feature.pushnotification.api.RecordCrmPushOpenedUseCase
import com.khangtm.pokepoke.feature.pushnotification.impl.data.remote.PushTokenApi
import com.khangtm.pokepoke.feature.pushnotification.impl.data.repository.CrmPushHistoryRepositoryImpl
import com.khangtm.pokepoke.feature.pushnotification.impl.data.repository.PushNotificationPermissionRepositoryImpl
import com.khangtm.pokepoke.feature.pushnotification.impl.data.repository.PushTokenRepositoryImpl
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.PushTokenBeforeLogout
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.PushTokenSessionCleaner
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.PushTokenSessionInitializer
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.repository.CrmPushHistoryRepository
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.repository.PushNotificationPermissionRepository
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.repository.PushTokenRepository
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase.MarkNotificationPermissionAskedUseCase
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase.MarkNotificationPermissionAskedUseCaseImpl
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase.ReceiveCrmPushUseCase
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase.ReceiveCrmPushUseCaseImpl
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase.RecordCrmPushOpenedUseCaseImpl
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase.ShouldRequestNotificationPermissionUseCase
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase.ShouldRequestNotificationPermissionUseCaseImpl
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase.SyncPushTokenUseCase
import com.khangtm.pokepoke.feature.pushnotification.impl.domain.usecase.SyncPushTokenUseCaseImpl
import com.khangtm.pokepoke.feature.pushnotification.impl.notification.CoilNotificationImageLoader
import com.khangtm.pokepoke.feature.pushnotification.impl.notification.NotificationImageLoader
import com.khangtm.pokepoke.feature.pushnotification.impl.presentation.PushNotificationPermissionShellEffect
import com.khangtm.pokepoke.feature.pushnotification.impl.presentation.PushTokenShellEffect
import com.khangtm.pokepoke.feature.pushnotification.impl.topic.FirebasePushTokenSource
import com.khangtm.pokepoke.feature.pushnotification.impl.topic.FirebasePushNotificationTopicSubscriber
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal abstract class PushNotificationBindingsModule {

    @Binds
    abstract fun bindTokenRepository(impl: PushTokenRepositoryImpl): PushTokenRepository

    @Binds
    abstract fun bindCrmHistory(impl: CrmPushHistoryRepositoryImpl): CrmPushHistoryRepository

    @Binds
    abstract fun bindSyncToken(impl: SyncPushTokenUseCaseImpl): SyncPushTokenUseCase

    @Binds
    abstract fun bindReceiveCrm(impl: ReceiveCrmPushUseCaseImpl): ReceiveCrmPushUseCase

    @Binds
    abstract fun bindRecordOpened(impl: RecordCrmPushOpenedUseCaseImpl): RecordCrmPushOpenedUseCase

    @Binds
    @IntoSet
    abstract fun bindInitializer(impl: PushTokenSessionInitializer): SessionInitializer

    @Binds
    @IntoSet
    abstract fun bindCleaner(impl: PushTokenSessionCleaner): SessionCleaner

    @Binds
    @IntoSet
    abstract fun bindBeforeLogout(impl: PushTokenBeforeLogout): BeforeLogoutAction

    @Binds
    abstract fun bindImageLoader(impl: CoilNotificationImageLoader): NotificationImageLoader

    @Binds
    abstract fun bindRepository(impl: PushNotificationPermissionRepositoryImpl): PushNotificationPermissionRepository

    @Binds
    abstract fun bindShouldRequest(impl: ShouldRequestNotificationPermissionUseCaseImpl): ShouldRequestNotificationPermissionUseCase

    @Binds
    abstract fun bindMarkAsked(impl: MarkNotificationPermissionAskedUseCaseImpl): MarkNotificationPermissionAskedUseCase
}

@Module
@InstallIn(SingletonComponent::class)
internal object PushNotificationEffectModule {

    @Provides
    @IntoSet
    fun provideShellEffect(): ShellEffect = PushNotificationPermissionShellEffect

    @Provides
    @IntoSet
    fun provideTokenShellEffect(): ShellEffect = PushTokenShellEffect

    @Provides
    fun provideTokenApi(factory: ApiServiceFactory): PushTokenApi = factory.create()
}

/**
 * Own module, and public, so `:app` tests replace only the Firebase call (`@TestInstallIn(replaces = [PushNotificationTopicModule::class])`)
 * and keep the rest of the feature. The implementation stays internal: only this function creates it.
 */
@Module
@InstallIn(SingletonComponent::class)
object PushNotificationTopicModule {

    @Provides
    fun provideSubscriber(@ApplicationContext context: Context, config: PushNotificationConfig): PushNotificationTopicSubscriber =
        FirebasePushNotificationTopicSubscriber(context, config)

    @Provides
    fun provideTokenSource(@ApplicationContext context: Context): PushTokenSource = FirebasePushTokenSource(context)
}
