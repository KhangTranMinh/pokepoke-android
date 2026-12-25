package com.khangtm.pokepoke.feature.quiz.impl.di

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.core.network.ApiServiceFactory
import com.khangtm.pokepoke.core.network.create
import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.explore.api.ExploreCard
import com.khangtm.pokepoke.feature.quiz.impl.data.QuizApi
import com.khangtm.pokepoke.feature.quiz.impl.data.QuizRepositoryImpl
import com.khangtm.pokepoke.feature.quiz.impl.domain.AnswerQuizUseCase
import com.khangtm.pokepoke.feature.quiz.impl.domain.AnswerQuizUseCaseImpl
import com.khangtm.pokepoke.feature.quiz.impl.domain.GetQuizBatchUseCase
import com.khangtm.pokepoke.feature.quiz.impl.domain.GetQuizBatchUseCaseImpl
import com.khangtm.pokepoke.feature.quiz.impl.domain.ObserveSecondsUntilUseCase
import com.khangtm.pokepoke.feature.quiz.impl.domain.ObserveSecondsUntilUseCaseImpl
import com.khangtm.pokepoke.feature.quiz.impl.domain.QuizRepository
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
