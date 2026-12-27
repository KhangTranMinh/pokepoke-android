package com.khangtm.pokepoke.feature.shop.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.deeplink.DeepLinkPattern
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.shop.api.ShopNavKey

private val Pattern = DeepLinkPattern("store")

/** `pokepoke://store` opens the Shop above the Me tab; login and the flag are up to the interceptors. */
internal val ShopDeepLinkHandler = DeepLinkHandler { link ->
    Pattern.match(link)?.let { NavRequest.ResetTo(listOf(ProfileNavKey, ShopNavKey)) }
}
