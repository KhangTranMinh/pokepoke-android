package com.khangtm.pokepoke.di.core

import android.content.Context
import com.khangtm.pokepoke.core.common.IoDispatcher
import com.khangtm.pokepoke.core.storage.api.KeyValueStoreFactory
import com.khangtm.pokepoke.core.storage.impl.KeyValueStoreFactory as createKeyValueStoreFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher

/** `:core:storage:impl`. */
@Module
@InstallIn(SingletonComponent::class)
internal object StorageModule {

    @Provides
    @Singleton
    fun provideKeyValueStoreFactory(
        @ApplicationContext context: Context,
        @IoDispatcher dispatcher: CoroutineDispatcher,
    ): KeyValueStoreFactory = createKeyValueStoreFactory(context, dispatcher)
}
