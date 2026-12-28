package com.khangtm.pokepoke.di.core

import com.khangtm.pokepoke.core.navigation.EntryProviderInstaller
import com.khangtm.pokepoke.core.navigation.NavigationInterceptor
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.core.navigation.TopLevelDestination
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.ActivityRetainedLifecycle
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.scopes.ActivityRetainedScoped
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/**
 * `:core:navigation`. Empty sets so the app builds when no feature contributes. Features contribute with `@IntoSet` in
 * modules installed in `SingletonComponent`; the activity-retained [Navigator] sees them through the parent component.
 */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class NavigationMultibindsModule {

    @Multibinds
    abstract fun interceptors(): Set<NavigationInterceptor>

    @Multibinds
    abstract fun entryProviderInstallers(): Set<EntryProviderInstaller>

    @Multibinds
    abstract fun topLevelDestinations(): Set<TopLevelDestination>
}

/** One back stack per activity-retained component: it survives a configuration change, not a new process. */
@Module
@InstallIn(ActivityRetainedComponent::class)
internal object NavigatorModule {

    @Provides
    @ActivityRetainedScoped
    fun provideNavigator(
        interceptors: Set<@JvmSuppressWildcards NavigationInterceptor>,
        lifecycle: ActivityRetainedLifecycle,
    ): Navigator {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        lifecycle.addOnClearedListener { scope.cancel() }
        return Navigator(interceptors, scope)
    }
}
