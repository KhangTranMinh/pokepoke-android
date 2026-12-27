package com.khangtm.pokepoke.feature.payment.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.deeplink.DeepLinkPattern
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.payment.api.SubscriptionNavKey

private val Plans = DeepLinkPattern("me/subscription")

/** `pokepoke://me/subscription` opens above the Me tab; login and the flag are up to the interceptors. */
internal val PaymentDeepLinkHandler = DeepLinkHandler { link ->
    Plans.match(link)?.let { NavRequest.ResetTo(listOf(ProfileNavKey, SubscriptionNavKey)) }
}
