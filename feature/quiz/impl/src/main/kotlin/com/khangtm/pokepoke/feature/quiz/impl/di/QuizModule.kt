package com.khangtm.pokepoke.feature.quiz.impl.di

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.explore.api.ExploreCard
import com.khangtm.pokepoke.feature.quiz.impl.data.remote.QuizApi
import com.khangtm.pokepoke.feature.quiz.impl.data.repository.QuizRepositoryImpl
import com.khangtm.pokepoke.feature.quiz.impl.domain.repository.QuizRepository
import com.khangtm.pokepoke.feature.quiz.impl.domain.usecase.AnswerQuizUseCase
import com.khangtm.pokepoke.feature.quiz.impl.domain.usecase.AnswerQuizUseCaseImpl
import com.khangtm.pokepoke.feature.quiz.impl.domain.usecase.GetQuizBatchUseCase
import com.khangtm.pokepoke.feature.quiz.impl.domain.usecase.GetQuizBatchUseCaseImpl
import com.khangtm.pokepoke.feature.quiz.impl.domain.usecase.ObserveSecondsUntilUseCase
import com.khangtm.pokepoke.feature.quiz.impl.domain.usecase.ObserveSecondsUntilUseCaseImpl
import com.khangtm.pokepoke.feature.quiz.impl.navigation.QuizDeepLinkHandler
import com.khangtm.pokepoke.feature.quiz.impl.navigation.QuizEntryInstaller
import com.khangtm.pokepoke.feature.quiz.impl.navigation.QuizExploreCard
import com.khangtm.pokepoke.feature.quiz.impl.navigation.QuizScreenNameMapper
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal abstract class QuizBindingsModule {

    @Binds
    abstract fun bindRepository(impl: QuizRepositoryImpl): QuizRepository

    @Binds
    abstract fun bindGetBatch(impl: GetQuizBatchUseCaseImpl): GetQuizBatchUseCase

    @Binds
    abstract fun bindAnswer(impl: AnswerQuizUseCaseImpl): AnswerQuizUseCase

    @Binds
    abstract fun bindObserveSecondsUntil(impl: ObserveSecondsUntilUseCaseImpl): ObserveSecondsUntilUseCase
}

@Module
@InstallIn(SingletonComponent::class)
internal object QuizProvidesModule {

    @Provides
    fun provideApi(factory: ApiServiceFactory): QuizApi = factory.create()

    @Provides
    @IntoSet
    fun provideEntryInstaller(): EntryProviderInstaller = QuizEntryInstaller

    @Provides
    @IntoSet
    fun provideDeepLinkHandler(): DeepLinkHandler = QuizDeepLinkHandler

    @Provides
    @IntoSet
    fun provideQuizScreenNameMapper(): ScreenNameMapper = QuizScreenNameMapper

    @Provides
    @IntoSet
    fun provideExploreCard(): ExploreCard = QuizExploreCard
}
