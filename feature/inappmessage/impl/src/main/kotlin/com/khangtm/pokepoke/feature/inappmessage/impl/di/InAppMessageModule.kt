package com.khangtm.pokepoke.feature.inappmessage.impl.di

import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.inappmessage.api.GetPromotionsEnabledUseCase
import com.khangtm.pokepoke.feature.inappmessage.api.InAppMessagePendingSignal
import com.khangtm.pokepoke.feature.inappmessage.api.SetPromotionsEnabledUseCase
import com.khangtm.pokepoke.feature.inappmessage.impl.data.remote.InAppMessageApi
import com.khangtm.pokepoke.feature.inappmessage.impl.data.remote.MessagePreferencesApi
import com.khangtm.pokepoke.feature.inappmessage.impl.data.repository.InAppMessageImageRepositoryImpl
import com.khangtm.pokepoke.feature.inappmessage.impl.data.repository.InAppMessagePendingRepositoryImpl
import com.khangtm.pokepoke.feature.inappmessage.impl.data.repository.InAppMessageRepositoryImpl
import com.khangtm.pokepoke.feature.inappmessage.impl.data.repository.MessagePreferenceRepositoryImpl
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository.InAppMessageImageRepository
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository.InAppMessagePendingRepository
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository.InAppMessageRepository
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.repository.MessagePreferenceRepository
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.GetPromotionsEnabledUseCaseImpl
import com.khangtm.pokepoke.feature.inappmessage.impl.domain.usecase.SetPromotionsEnabledUseCaseImpl
import com.khangtm.pokepoke.feature.inappmessage.impl.presentation.InAppMessageShellCover
import com.khangtm.pokepoke.feature.main.api.ShellCover
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal abstract class InAppMessageBindingsModule {

    @Binds
    abstract fun bindRepository(impl: InAppMessageRepositoryImpl): InAppMessageRepository

    @Binds
    abstract fun bindImages(impl: InAppMessageImageRepositoryImpl): InAppMessageImageRepository

    @Binds
    abstract fun bindPending(impl: InAppMessagePendingRepositoryImpl): InAppMessagePendingRepository

    @Binds
    abstract fun bindPendingSignal(impl: InAppMessagePendingRepositoryImpl): InAppMessagePendingSignal

    @Binds
    abstract fun bindPreferences(impl: MessagePreferenceRepositoryImpl): MessagePreferenceRepository

    @Binds
    abstract fun bindGetPromotions(impl: GetPromotionsEnabledUseCaseImpl): GetPromotionsEnabledUseCase

    @Binds
    abstract fun bindSetPromotions(impl: SetPromotionsEnabledUseCaseImpl): SetPromotionsEnabledUseCase
}

@Module
@InstallIn(SingletonComponent::class)
internal object InAppMessageProvidesModule {

    @Provides
    fun provideApi(factory: ApiServiceFactory): InAppMessageApi = factory.create()

    @Provides
    fun providePreferencesApi(factory: ApiServiceFactory): MessagePreferencesApi = factory.create()

    @Provides
    @IntoSet
    fun provideShellCover(): ShellCover = InAppMessageShellCover
}
