package com.khangtm.pokepoke.feature.crossplatform.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.deeplink.DeepLinkPattern
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.crossplatform.api.RewardsNavKey
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey

private val PaymentPattern = DeepLinkPattern("rewards")
private val CartPattern = DeepLinkPattern("rewards/cart")

/**
 * `pokepoke://rewards` and `pokepoke://rewards/cart` open the reward shop above the Explore tab, on the shop or on the
 * cart; login and the flag are up to the interceptors.
 */
internal val RewardsDeepLinkHandler = DeepLinkHandler { link ->
    val startPath = when {
        PaymentPattern.match(link) != null -> RewardsNavKey.START_SHOP
        CartPattern.match(link) != null -> RewardsNavKey.START_CART
        else -> null
    }
    startPath?.let { NavRequest.ResetTo(listOf(ExploreNavKey, RewardsNavKey(it))) }
}
