package com.khangtm.pokepoke.feature.crossplatform.impl.di

import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection.CollectionPageFactory
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection.FlutterCollectionPage
import com.khangtm.pokepoke.collection_host.CollectionPage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Apart from the other bindings and public so the tests of `:app` can replace it: they cannot run a Flutter engine. */
@Module
@InstallIn(SingletonComponent::class)
object CollectionPageModule {

    @Provides
    fun provideCollectionPageFactory(): CollectionPageFactory =
        CollectionPageFactory { context, hostApi, config, callbacks ->
            FlutterCollectionPage(CollectionPage(context, hostApi, config, callbacks))
        }
}
