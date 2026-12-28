package com.khangtm.pokepoke.feature.explore.impl.navigation

import androidx.navigation3.runtime.NavKey
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.TopLevelDestination
import com.khangtm.pokepoke.feature.explore.api.ExploreNavKey
import com.khangtm.pokepoke.feature.explore.impl.domain.usecase.ObserveExploreCardsUseCase
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.translation.R
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** The Explore tab, second in the bar; hidden while it has no card to show. */
internal class ExploreTopLevelDestination @Inject constructor(
    observeExploreCards: ObserveExploreCardsUseCase,
) : TopLevelDestination {
    override val key: NavKey = ExploreNavKey
    override val order: Int = 1
    override val label: Int = R.string.explore_tab
    override val icon = PokeIcons.Explore
    override val selectedIcon = PokeIcons.ExploreSelected
    override val isVisible: Flow<Boolean> = observeExploreCards()
        .map { (it as? AppResult.Success)?.value.orEmpty().isNotEmpty() }
        .distinctUntilChanged()
}
