package com.khangtm.pokepoke.feature.shop.api

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.navigation.FullScreen
import com.khangtm.pokepoke.core.navigation.NoInterruption
import com.khangtm.pokepoke.core.navigation.RequiresAuth
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.FeatureGated

/**
 * The Shop: credit packs. Pushed from the Me tab, the chat and the reward shop, and by the deeplink `store`. Needs a
 * signed-in user and the `topup` flag.
 */
data object ShopNavKey : NavKey, RequiresAuth, FeatureGated, FullScreen, NoInterruption {
    override val feature: AppFeature get() = AppFeature.TOPUP
}
