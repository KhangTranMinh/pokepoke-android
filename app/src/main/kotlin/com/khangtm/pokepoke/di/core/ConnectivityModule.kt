package com.khangtm.pokepoke.di.core

import android.content.Context
import com.khangtm.pokepoke.core.connectivity.NetworkMonitor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** `:core:connectivity`. */
@Module
@InstallIn(SingletonComponent::class)
internal object ConnectivityModule {

    @Provides
    @Singleton
    fun provideNetworkMonitor(@ApplicationContext context: Context): NetworkMonitor = NetworkMonitor(context)
}
