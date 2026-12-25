package com.khangtm.pokepoke.feature.crossplatform.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLink
import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.deeplink.DeepLinkPattern
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.crossplatform.api.CrossPlatformConfig
import com.khangtm.pokepoke.feature.crossplatform.api.CrossPlatformDemoNavKey
import com.khangtm.pokepoke.feature.home.api.HomeNavKey
import javax.inject.Inject

/**
 * `<scheme>://debug/cross-platform` opens the trial page above Home; nothing else opens it. Does nothing in prod
 * ([CrossPlatformConfig]). The auth and feature flag interceptors handle the key.
 */
internal class CrossPlatformDeepLinkHandler @Inject constructor(
    private val config: CrossPlatformConfig,
) : DeepLinkHandler {

    private val pattern = DeepLinkPattern("debug/cross-platform")

    override fun handle(link: DeepLink): NavRequest? {
        if (!config.demoEnabled) return null
        return pattern.match(link)?.let { NavRequest.ResetTo(listOf(HomeNavKey, CrossPlatformDemoNavKey)) }
    }
}
