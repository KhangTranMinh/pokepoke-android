package com.khangtm.pokepoke.e2e

import com.khangtm.pokepoke.feature.crossplatform.impl.di.CollectionPageModule
import com.khangtm.pokepoke.feature.crossplatform.impl.presentation.collection.CollectionPageFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import java.util.concurrent.CopyOnWriteArrayList
import javax.inject.Singleton

/** Replaces the Flutter page: Robolectric cannot run the engine. [FakeCollectionPages] has the pages opened. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [CollectionPageModule::class])
internal object TestCollectionPageModule {

    @Provides
    @Singleton
    fun providePages(): FakeCollectionPages = FakeCollectionPages()

    @Provides
    fun provideFactory(pages: FakeCollectionPages): CollectionPageFactory =
        CollectionPageFactory { _, hostApi, config, callbacks ->
            FakeCollectionPage(hostApi, config, callbacks).also { pages.opened += it }
        }
}

internal class FakeCollectionPages {
    val opened = CopyOnWriteArrayList<FakeCollectionPage>()
}
