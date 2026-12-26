package com.khangtm.pokepoke.feature.chat.impl.di

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.chat.impl.data.remote.ChatApi
import com.khangtm.pokepoke.feature.chat.impl.data.repository.ChatRepositoryImpl
import com.khangtm.pokepoke.feature.chat.impl.domain.repository.ChatRepository
import com.khangtm.pokepoke.feature.chat.impl.domain.usecase.GetChatIntroUseCase
import com.khangtm.pokepoke.feature.chat.impl.domain.usecase.GetChatIntroUseCaseImpl
import com.khangtm.pokepoke.feature.chat.impl.domain.usecase.SendChatMessageUseCase
import com.khangtm.pokepoke.feature.chat.impl.domain.usecase.SendChatMessageUseCaseImpl
import com.khangtm.pokepoke.feature.chat.impl.navigation.ChatDeepLinkHandler
import com.khangtm.pokepoke.feature.chat.impl.navigation.ChatEntryInstaller
import com.khangtm.pokepoke.feature.chat.impl.navigation.ChatScreenNameMapper
import com.khangtm.pokepoke.feature.chat.impl.presentation.ChatShellOverlay
import com.khangtm.pokepoke.feature.main.api.ShellOverlay
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal abstract class ChatBindingsModule {

    @Binds
    abstract fun bindRepository(impl: ChatRepositoryImpl): ChatRepository

    @Binds
    abstract fun bindGetIntro(impl: GetChatIntroUseCaseImpl): GetChatIntroUseCase

    @Binds
    abstract fun bindSendMessage(impl: SendChatMessageUseCaseImpl): SendChatMessageUseCase
}

@Module
@InstallIn(SingletonComponent::class)
internal object ChatProvidesModule {

    @Provides
    fun provideApi(factory: ApiServiceFactory): ChatApi = factory.create()

    @Provides
    @IntoSet
    fun provideEntryInstaller(): EntryProviderInstaller = ChatEntryInstaller

    @Provides
    @IntoSet
    fun provideDeepLinkHandler(): DeepLinkHandler = ChatDeepLinkHandler

    @Provides
    @IntoSet
    fun provideChatScreenNameMapper(): ScreenNameMapper = ChatScreenNameMapper

    @Provides
    @IntoSet
    fun provideShellOverlay(): ShellOverlay = ChatShellOverlay
}
