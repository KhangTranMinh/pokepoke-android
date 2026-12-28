package com.khangtm.pokepoke.di.core

import android.content.Context
import com.khangtm.pokepoke.core.common.IoDispatcher
import com.khangtm.pokepoke.core.securestorage.api.SecureStorageFactory
import com.khangtm.pokepoke.core.securestorage.impl.SecureStorageFactory as createSecureStorageFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher

/** `:core:securestorage:impl`. */
@Module
@InstallIn(SingletonComponent::class)
internal object SecureStorageModule {

    @Provides
    @Singleton
    fun provideSecureStorageFactory(
        @ApplicationContext context: Context,
        @IoDispatcher dispatcher: CoroutineDispatcher,
    ): SecureStorageFactory = createSecureStorageFactory(context, dispatcher)
}
