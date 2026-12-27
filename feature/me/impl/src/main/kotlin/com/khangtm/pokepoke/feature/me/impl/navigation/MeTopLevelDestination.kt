package com.khangtm.pokepoke.feature.me.impl.navigation

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.navigation.TopLevelDestination
import com.khangtm.pokepoke.feature.me.api.MeNavKey
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.translation.R

/** The Me tab, last in the bar. */
internal object MeTopLevelDestination : TopLevelDestination {
    override val key: NavKey = MeNavKey
    override val order: Int = 3
    override val label: Int = R.string.me_tab
    override val icon = PokeIcons.Me
    override val selectedIcon = PokeIcons.MeSelected
}
