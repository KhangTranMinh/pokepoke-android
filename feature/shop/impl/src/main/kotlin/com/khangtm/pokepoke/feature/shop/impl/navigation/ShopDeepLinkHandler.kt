package com.khangtm.pokepoke.feature.shop.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.deeplink.DeepLinkPattern
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.shop.api.ShopNavKey
import com.khangtm.pokepoke.feature.shop.api.SubscriptionNavKey

private val Shop = DeepLinkPattern("store")
private val Plans = DeepLinkPattern("store/subscription")

/**
 * `pokepoke://store` and `pokepoke://store/subscription` open above the Me tab; login and the flags are up to the
 * interceptors.
 */
internal val ShopDeepLinkHandler = DeepLinkHandler { link ->
    val key = when {
        Shop.match(link) != null -> ShopNavKey
        Plans.match(link) != null -> SubscriptionNavKey
        else -> null
    }
    key?.let { NavRequest.ResetTo(listOf(ProfileNavKey, it)) }
}
