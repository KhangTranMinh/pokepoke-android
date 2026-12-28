package com.khangtm.pokepoke.di.core

import android.content.Context
import com.khangtm.pokepoke.core.deeplink.DeepLinkConfig
import com.khangtm.pokepoke.core.deeplink.DeepLinkDispatcher
import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.deeplink.DeepLinkIntentFactory
import com.khangtm.pokepoke.core.navigation.Navigator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds

/** `:core:deeplink`. Empty set so the app builds when no feature contributes; features add handlers with `@IntoSet`. */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class DeepLinkModule {

    @Multibinds
    abstract fun handlers(): Set<DeepLinkHandler>

    companion object {

        @Provides
        fun provideIntentFactory(@ApplicationContext context: Context): DeepLinkIntentFactory = DeepLinkIntentFactory(context)
    }
}

/** In the activity-retained component because the dispatcher needs the activity-retained `Navigator`. */
@Module
@InstallIn(ActivityRetainedComponent::class)
internal object DeepLinkDispatcherModule {

    @Provides
    fun provideDispatcher(
        config: DeepLinkConfig,
        handlers: Set<@JvmSuppressWildcards DeepLinkHandler>,
        navigator: Navigator,
    ): DeepLinkDispatcher = DeepLinkDispatcher(config, handlers, navigator)
}
