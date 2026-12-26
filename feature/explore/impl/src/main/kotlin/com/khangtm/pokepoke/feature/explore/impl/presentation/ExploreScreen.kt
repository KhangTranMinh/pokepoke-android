package com.khangtm.pokepoke.feature.explore.impl.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.feature.explore.impl.presentation.components.EntryCard
import com.khangtm.pokepoke.ui.common.EmptyState
import com.khangtm.pokepoke.ui.common.LoadingState
import com.khangtm.pokepoke.ui.common.LocalShellOverlayPadding
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.designsystem.PokeTopAppBar
import com.khangtm.pokepoke.ui.translation.R

/** One column on a phone, two on a window wide enough for two cards of this width. */
private val MinCardWidth = 320.dp

private val MaxGridWidth = 900.dp

@Composable
internal fun ExploreScreen(
    state: ExploreUiState,
    onAction: (ExploreUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PokeTopAppBar(title = stringResource(R.string.explore_title)) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            when {
                state.cards == null -> LoadingState()
                // Only for a moment: the shell hides the tab and leaves it.
                state.cards.isEmpty() -> EmptyState(title = stringResource(R.string.explore_empty))
                else -> Cards(state.cards, state.showsLoginHint, onAction)
            }
        }
    }
}

@Composable
private fun Cards(cards: List<ExploreCardUiState>, showsLoginHint: Boolean, onAction: (ExploreUiAction) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(MinCardWidth),
        modifier = Modifier.widthIn(max = MaxGridWidth).fillMaxSize(),
        contentPadding = PaddingValues(
            start = PokeSpacing.lg,
            top = PokeSpacing.lg,
            end = PokeSpacing.lg,
            bottom = PokeSpacing.lg + LocalShellOverlayPadding.current,
        ),
        horizontalArrangement = Arrangement.spacedBy(PokeSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(PokeSpacing.lg),
    ) {
        items(cards, key = { it.id }) { card ->
            EntryCard(card, showsLoginHint, onClick = { onAction(ExploreUiAction.CardClicked(card.id)) })
        }
    }
}
