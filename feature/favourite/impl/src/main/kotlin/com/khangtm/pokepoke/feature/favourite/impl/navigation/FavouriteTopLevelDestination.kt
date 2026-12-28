package com.khangtm.pokepoke.feature.favourite.impl.navigation

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.navigation.TopLevelDestination
import com.khangtm.pokepoke.feature.favourite.api.FavouriteNavKey
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.translation.R

/** The Favourites tab, after Home and Explore. */
internal object FavouriteTopLevelDestination : TopLevelDestination {
    override val key: NavKey = FavouriteNavKey
    override val order: Int = 2
    override val label: Int = R.string.favourite_tab
    override val icon = PokeIcons.Favourite
    override val selectedIcon = PokeIcons.FavouriteSelected
}
