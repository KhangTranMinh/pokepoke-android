package com.khangtm.pokepoke.feature.explore.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.deeplink.DeepLinkPattern
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey

private val ExplorePattern = DeepLinkPattern("explore")

/** `pokepoke://explore` opens the Explore tab; while it is hidden, [ExploreNavigationInterceptor] sends it Home. */
internal val ExploreDeepLinkHandler = DeepLinkHandler { link ->
    if (ExplorePattern.match(link) != null) NavRequest.ResetTo(listOf(ExploreNavKey)) else null
}
