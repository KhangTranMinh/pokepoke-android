package com.khangtm.pokepoke.feature.shop.api

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.navigation.FullScreen
import com.khangtm.pokepoke.core.navigation.NoInterruption
import com.khangtm.pokepoke.core.navigation.RequiresAuth
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.FeatureGated

/**
 * The subscription plans. Pushed from the Shop and the Me tab, and by the deeplink `store/subscription`. Needs a
 * signed-in user and the `subscription` flag.
 */
data object SubscriptionNavKey : NavKey, RequiresAuth, FeatureGated, FullScreen, NoInterruption {
    override val feature: AppFeature get() = AppFeature.SUBSCRIPTION
}
