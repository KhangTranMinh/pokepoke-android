package com.khangtm.pokepoke.feature.featureflag.api

/**
 * `NavKey` of a screen behind a flag. Opening it while [feature] is off goes to Home, and the screen is left when
 * the flag turns off; both show "This feature is paused".
 */
interface FeatureGated {
    val feature: AppFeature
}
