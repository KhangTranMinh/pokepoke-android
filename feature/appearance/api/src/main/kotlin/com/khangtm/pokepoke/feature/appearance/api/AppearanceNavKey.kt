package com.khangtm.pokepoke.feature.appearance.api

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.navigation.FullScreen
import com.khangtm.pokepoke.core.navigation.RequiresAuth
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.FeatureGated

/** The avatar and frame of the user. Needs a signed-in user and the `appearance` flag. */
data object AppearanceNavKey : NavKey, RequiresAuth, FeatureGated, FullScreen {
    override val feature: AppFeature get() = AppFeature.APPEARANCE
}
