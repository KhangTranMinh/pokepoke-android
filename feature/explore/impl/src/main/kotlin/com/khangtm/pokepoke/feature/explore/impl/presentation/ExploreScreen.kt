package com.khangtm.pokepoke.feature.explore.impl.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.feature.explore.impl.presentation.components.EntryCard
import com.khangtm.pokepoke.ui.designsystem.component.LocalShellOverlayPadding
import com.khangtm.pokepoke.ui.designsystem.component.PokeTopAppBar
import com.khangtm.pokepoke.ui.designsystem.component.state.EmptyState
import com.khangtm.pokepoke.ui.designsystem.component.state.LoadingState
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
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

/**
 * Rows of as many cards as fit, the cards of a row as tall as the tallest. Not a lazy grid: it cannot make the cards of
 * a row even, and there are only a few.
 */
@Composable
private fun Cards(cards: List<ExploreCardUiState>, showsLoginHint: Boolean, onAction: (ExploreUiAction) -> Unit) {
    BoxWithConstraints(Modifier.widthIn(max = MaxGridWidth).fillMaxSize()) {
        val columns = ((maxWidth - PokeSpacing.md) / (MinCardWidth + PokeSpacing.md)).toInt().coerceAtLeast(1)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = PokeSpacing.md,
                top = PokeSpacing.md,
                end = PokeSpacing.md,
                bottom = PokeSpacing.md + LocalShellOverlayPadding.current,
            ),
            verticalArrangement = Arrangement.spacedBy(PokeSpacing.md),
        ) {
            items(cards.chunked(columns), key = { row -> row.first().id }) { row ->
                Row(
                    modifier = Modifier.height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(PokeSpacing.md),
                ) {
                    row.forEach { card ->
                        EntryCard(
                            card,
                            showsLoginHint,
                            onClick = { onAction(ExploreUiAction.CardClicked(card.id)) },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
