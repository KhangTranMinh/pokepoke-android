package com.khangtm.pokepoke.feature.onboarding.impl.navigation

import com.khangtm.pokepoke.feature.analytics.api.ScreenNameMapper
import com.khangtm.pokepoke.feature.analytics.api.ScreenView
import com.khangtm.pokepoke.feature.onboarding.api.OnboardingNavKey

/** Screen names of `screen_viewed` (backend `docs/api.md` §15.3). */
internal val OnboardingScreenNameMapper = ScreenNameMapper { key ->
    when (key) {
        is OnboardingNavKey -> ScreenView("onboarding")
        else -> null
    }
}
