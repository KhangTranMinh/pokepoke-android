package com.khangtm.pokepoke.feature.favourite.impl.presentation.favourite.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.ui.common.EmptyState
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.translation.R

/** Shown in the detail pane of the list-detail layout while nothing is selected (screens.md §1.3). */
@Composable
internal fun DetailPlaceholder(modifier: Modifier = Modifier) {
    EmptyState(
        title = stringResource(R.string.home_detail_placeholder),
        modifier = modifier,
        icon = PokeIcons.Pokeball,
    )
}
