package com.khangtm.pokepoke.di.core

import android.content.Context
import com.khangtm.pokepoke.core.common.AppInfo
import com.khangtm.pokepoke.core.common.ApplicationScope
import com.khangtm.pokepoke.core.common.Clock
import com.khangtm.pokepoke.core.common.IoDispatcher
import com.khangtm.pokepoke.core.common.android.AppInfo as createAppInfo
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** `:core:common-kotlin` and `:core:common-android`. */
@Module
@InstallIn(SingletonComponent::class)
internal object CommonModule {

    @Provides
    fun provideAppInfo(@ApplicationContext context: Context): AppInfo = createAppInfo(context)

    @Provides
    fun provideClock(): Clock = Clock { System.currentTimeMillis() }

    @Provides
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope = applicationScope(Dispatchers.Default)

    /** Outlives every screen; a failing child does not cancel the others. */
    fun applicationScope(dispatcher: CoroutineDispatcher): CoroutineScope = CoroutineScope(SupervisorJob() + dispatcher)
}
