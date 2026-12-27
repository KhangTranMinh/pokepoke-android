package com.khangtm.pokepoke.feature.crossplatform.api

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.navigation.FullScreen
import com.khangtm.pokepoke.core.navigation.NoInterruption
import com.khangtm.pokepoke.core.navigation.RequiresAuth
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.FeatureGated

/**
 * The reward shop, the Compose Multiplatform page: pushed from the Explore tab and by the deeplinks `rewards` and
 * `rewards/cart`. [startPath] is the screen the page opens on, `rewards` or `rewards/cart`; moving inside the page
 * does not change the key. Needs a signed-in user and the `rewards` flag.
 */
data class RewardsNavKey(val startPath: String = START_SHOP) : NavKey, RequiresAuth, FeatureGated, FullScreen, NoInterruption {
    override val feature: AppFeature get() = AppFeature.REWARDS

    companion object {
        const val START_SHOP = "rewards"
        const val START_CART = "rewards/cart"
    }
}
