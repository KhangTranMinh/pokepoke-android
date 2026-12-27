package com.khangtm.pokepoke.feature.crossplatform.impl.navigation

import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.crossplatform.api.CollectionNavKey
import com.khangtm.pokepoke.feature.crossplatform.api.CrossPlatformDemoNavKey
import com.khangtm.pokepoke.feature.crossplatform.api.RewardsNavKey

/** Screen names of `screen_viewed` (backend `docs/api.md` §15.3). */
internal val CrossPlatformScreenNameMapper = ScreenNameMapper { key ->
    when (key) {
        CrossPlatformDemoNavKey -> ScreenView("cross_platform_demo")
        // The pages report `rewards` / `cart` / `collection` themselves: a name here would count the screen twice.
        is RewardsNavKey -> null
        CollectionNavKey -> null
        else -> null
    }
}
