package com.khangtm.pokepoke.feature.crossplatform.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.deeplink.DeepLinkPattern
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.crossplatform.api.CollectionNavKey
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey

private val Pattern = DeepLinkPattern("collection")

/** `pokepoke://collection` opens the card collection above the Explore tab; login and the flag are up to the interceptors. */
internal val CollectionDeepLinkHandler = DeepLinkHandler { link ->
    Pattern.match(link)?.let { NavRequest.ResetTo(listOf(ExploreNavKey, CollectionNavKey)) }
}
