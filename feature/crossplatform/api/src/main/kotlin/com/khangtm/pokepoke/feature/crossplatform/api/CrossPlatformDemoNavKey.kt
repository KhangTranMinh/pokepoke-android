package com.khangtm.pokepoke.feature.crossplatform.api

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.navigation.FullScreen
import com.khangtm.pokepoke.core.navigation.NoInterruption
import com.khangtm.pokepoke.core.navigation.RequiresAuth
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.FeatureGated

/**
 * Trial screen of the Compose Multiplatform page (`debug/cross-platform`). The real reward shop and collection get
 * their own keys.
 */
data object CrossPlatformDemoNavKey : NavKey, RequiresAuth, FeatureGated, FullScreen, NoInterruption {
    override val feature: AppFeature get() = AppFeature.CROSS_PLATFORM_DEMO
}
