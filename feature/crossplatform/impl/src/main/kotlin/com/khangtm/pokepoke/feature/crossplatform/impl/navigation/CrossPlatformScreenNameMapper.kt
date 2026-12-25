package com.khangtm.pokepoke.feature.crossplatform.impl.navigation

import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.crossplatform.api.CrossPlatformDemoNavKey

/** Screen names of `screen_viewed` (backend `docs/api.md` §15.3). */
internal val CrossPlatformScreenNameMapper = ScreenNameMapper { key ->
    when (key) {
        CrossPlatformDemoNavKey -> ScreenView("cross_platform_demo")
        else -> null
    }
}
