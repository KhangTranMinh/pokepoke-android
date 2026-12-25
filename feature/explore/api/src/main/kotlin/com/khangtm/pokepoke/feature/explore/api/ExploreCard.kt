package com.khangtm.pokepoke.feature.explore.api

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey

/**
 * Extension point of the Explore tab: a feature contributes its entry card with Hilt `@IntoSet`
 * (docs/design/contracts.md §12h). While no card is visible the tab is hidden.
 *
 * [target] is pushed on tap and decides the rest: a `FeatureGated` key hides the card while its flag is off, a
 * `RequiresAuth` key makes a signed-out user sign in first.
 */
data class ExploreCard(
    /** Unique; also the tie breaker of [order]. */
    val id: String,
    /** Lower comes first. Quiz = 100, rewards = 200, collection = 300. */
    val order: Int,
    @param:StringRes val title: Int,
    @param:StringRes val description: Int,
    @param:StringRes val actionLabel: Int,
    /** A one-color drawable (vector); the tab tints it with the theme. */
    @param:DrawableRes val illustration: Int,
    val target: NavKey,
)
