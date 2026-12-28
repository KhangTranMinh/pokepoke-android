package com.khangtm.pokepoke.feature.chatbot.impl.di

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.chatbot.impl.data.remote.ChatbotApi
import com.khangtm.pokepoke.feature.chatbot.impl.data.repository.ChatbotRepositoryImpl
import com.khangtm.pokepoke.feature.chatbot.impl.domain.repository.ChatbotRepository
import com.khangtm.pokepoke.feature.chatbot.impl.domain.usecase.GetChatbotIntroUseCase
import com.khangtm.pokepoke.feature.chatbot.impl.domain.usecase.GetChatbotIntroUseCaseImpl
import com.khangtm.pokepoke.feature.chatbot.impl.domain.usecase.SendChatbotMessageUseCase
import com.khangtm.pokepoke.feature.chatbot.impl.domain.usecase.SendChatbotMessageUseCaseImpl
import com.khangtm.pokepoke.feature.chatbot.impl.navigation.ChatbotDeepLinkHandler
import com.khangtm.pokepoke.feature.chatbot.impl.navigation.ChatbotEntryInstaller
import com.khangtm.pokepoke.feature.chatbot.impl.navigation.ChatbotScreenNameMapper
import com.khangtm.pokepoke.feature.chatbot.impl.presentation.ChatbotShellOverlay
import com.khangtm.pokepoke.feature.main.api.ShellOverlay
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal abstract class ChatbotBindingsModule {

    @Binds
    abstract fun bindRepository(impl: ChatbotRepositoryImpl): ChatbotRepository

    @Binds
    abstract fun bindGetIntro(impl: GetChatbotIntroUseCaseImpl): GetChatbotIntroUseCase

    @Binds
    abstract fun bindSendMessage(impl: SendChatbotMessageUseCaseImpl): SendChatbotMessageUseCase
}

@Module
@InstallIn(SingletonComponent::class)
internal object ChatbotProvidesModule {

    @Provides
    fun provideApi(factory: ApiServiceFactory): ChatbotApi = factory.create()

    @Provides
    @IntoSet
    fun provideEntryInstaller(): EntryProviderInstaller = ChatbotEntryInstaller

    @Provides
    @IntoSet
    fun provideDeepLinkHandler(): DeepLinkHandler = ChatbotDeepLinkHandler

    @Provides
    @IntoSet
    fun provideChatbotScreenNameMapper(): ScreenNameMapper = ChatbotScreenNameMapper

    @Provides
    @IntoSet
    fun provideShellOverlay(): ShellOverlay = ChatbotShellOverlay
}
