package com.khangtm.pokepoke.feature.credit.impl.navigation

import com.khangtm.pokepoke.core.deeplink.DeepLinkHandler
import com.khangtm.pokepoke.core.deeplink.DeepLinkPattern
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.feature.credit.api.CreditHistoryNavKey
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey

private val CreditPattern = DeepLinkPattern("me/credit")

/**
 * `pokepoke://me/credit` opens the history above the Me tab. The auth and feature flag interceptors handle the key
 * (login first, Home with a notice when the flag is off).
 */
internal val CreditDeepLinkHandler = DeepLinkHandler { link ->
    CreditPattern.match(link)?.let { NavRequest.ResetTo(listOf(ProfileNavKey, CreditHistoryNavKey)) }
}
