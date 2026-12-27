package com.khangtm.pokepoke.feature.main.impl.di

import com.khangtm.pokepoke.feature.main.api.ShellCover
import com.khangtm.pokepoke.feature.main.api.ShellEffect
import com.khangtm.pokepoke.feature.main.api.ShellOverlay
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds

/** Empty sets so the app builds when no feature contributes; features add effects and overlays with `@IntoSet`. */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class MainModule {

    @Multibinds
    abstract fun shellEffects(): Set<ShellEffect>

    @Multibinds
    abstract fun shellOverlays(): Set<ShellOverlay>

    @Multibinds
    abstract fun shellCovers(): Set<ShellCover>
}
