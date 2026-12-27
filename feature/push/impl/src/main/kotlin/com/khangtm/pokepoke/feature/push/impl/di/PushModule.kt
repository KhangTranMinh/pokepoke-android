package com.khangtm.pokepoke.feature.push.impl.di

import android.content.Context
import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.auth.api.BeforeLogoutAction
import com.khangtm.pokepoke.feature.auth.api.SessionCleaner
import com.khangtm.pokepoke.feature.auth.api.SessionInitializer
import com.khangtm.pokepoke.feature.main.api.ShellEffect
import com.khangtm.pokepoke.feature.push.api.PushConfig
import com.khangtm.pokepoke.feature.push.api.PushTokenSource
import com.khangtm.pokepoke.feature.push.api.PushTopicSubscriber
import com.khangtm.pokepoke.feature.push.api.RecordCrmPushOpenedUseCase
import com.khangtm.pokepoke.feature.push.impl.data.remote.PushTokenApi
import com.khangtm.pokepoke.feature.push.impl.data.repository.CrmPushHistoryRepositoryImpl
import com.khangtm.pokepoke.feature.push.impl.data.repository.PushPermissionRepositoryImpl
import com.khangtm.pokepoke.feature.push.impl.data.repository.PushTokenRepositoryImpl
import com.khangtm.pokepoke.feature.push.impl.domain.PushTokenBeforeLogout
import com.khangtm.pokepoke.feature.push.impl.domain.PushTokenSessionCleaner
import com.khangtm.pokepoke.feature.push.impl.domain.PushTokenSessionInitializer
import com.khangtm.pokepoke.feature.push.impl.domain.repository.CrmPushHistoryRepository
import com.khangtm.pokepoke.feature.push.impl.domain.repository.PushPermissionRepository
import com.khangtm.pokepoke.feature.push.impl.domain.repository.PushTokenRepository
import com.khangtm.pokepoke.feature.push.impl.domain.usecase.MarkNotificationPermissionAskedUseCase
import com.khangtm.pokepoke.feature.push.impl.domain.usecase.MarkNotificationPermissionAskedUseCaseImpl
import com.khangtm.pokepoke.feature.push.impl.domain.usecase.ReceiveCrmPushUseCase
import com.khangtm.pokepoke.feature.push.impl.domain.usecase.ReceiveCrmPushUseCaseImpl
import com.khangtm.pokepoke.feature.push.impl.domain.usecase.RecordCrmPushOpenedUseCaseImpl
import com.khangtm.pokepoke.feature.push.impl.domain.usecase.ShouldRequestNotificationPermissionUseCase
import com.khangtm.pokepoke.feature.push.impl.domain.usecase.ShouldRequestNotificationPermissionUseCaseImpl
import com.khangtm.pokepoke.feature.push.impl.domain.usecase.SyncPushTokenUseCase
import com.khangtm.pokepoke.feature.push.impl.domain.usecase.SyncPushTokenUseCaseImpl
import com.khangtm.pokepoke.feature.push.impl.notification.CoilNotificationImageLoader
import com.khangtm.pokepoke.feature.push.impl.notification.NotificationImageLoader
import com.khangtm.pokepoke.feature.push.impl.presentation.PushPermissionShellEffect
import com.khangtm.pokepoke.feature.push.impl.presentation.PushTokenShellEffect
import com.khangtm.pokepoke.feature.push.impl.topic.FirebasePushTokenSource
import com.khangtm.pokepoke.feature.push.impl.topic.FirebasePushTopicSubscriber
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal abstract class PushBindingsModule {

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
    abstract fun bindRepository(impl: PushPermissionRepositoryImpl): PushPermissionRepository

    @Binds
    abstract fun bindShouldRequest(impl: ShouldRequestNotificationPermissionUseCaseImpl): ShouldRequestNotificationPermissionUseCase

    @Binds
    abstract fun bindMarkAsked(impl: MarkNotificationPermissionAskedUseCaseImpl): MarkNotificationPermissionAskedUseCase
}

@Module
@InstallIn(SingletonComponent::class)
internal object PushEffectModule {

    @Provides
    @IntoSet
    fun provideShellEffect(): ShellEffect = PushPermissionShellEffect

    @Provides
    @IntoSet
    fun provideTokenShellEffect(): ShellEffect = PushTokenShellEffect

    @Provides
    fun provideTokenApi(factory: ApiServiceFactory): PushTokenApi = factory.create()
}

/**
 * Own module, and public, so `:app` tests replace only the Firebase call (`@TestInstallIn(replaces = [PushTopicModule::class])`)
 * and keep the rest of the feature. The implementation stays internal: only this function creates it.
 */
@Module
@InstallIn(SingletonComponent::class)
object PushTopicModule {

    @Provides
    fun provideSubscriber(@ApplicationContext context: Context, config: PushConfig): PushTopicSubscriber =
        FirebasePushTopicSubscriber(context, config)

    @Provides
    fun provideTokenSource(@ApplicationContext context: Context): PushTokenSource = FirebasePushTokenSource(context)
}
