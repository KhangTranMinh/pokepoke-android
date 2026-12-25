package com.khangtm.pokepoke.feature.explore.impl.presentation.explore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.ui.common.EmptyState
import com.khangtm.pokepoke.ui.common.LoadingState
import com.khangtm.pokepoke.ui.common.asString
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.designsystem.PokeTopAppBar
import com.khangtm.pokepoke.ui.translation.R

/** One column on a phone, two on a window wide enough for two cards of this width. */
private val MinCardWidth = 320.dp
private val MaxGridWidth = 900.dp
private val IllustrationHeight = 120.dp
private val IllustrationSize = 56.dp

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
        contentPadding = PaddingValues(PokeSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(PokeSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(PokeSpacing.lg),
    ) {
        items(cards, key = { it.id }) { card ->
            EntryCard(card, showsLoginHint, onClick = { onAction(ExploreUiAction.CardClicked(card.id)) })
        }
    }
}

/** The whole card is one button: TalkBack reads title, description, action and the sign-in line together. */
@Composable
private fun EntryCard(card: ExploreCardUiState, showsLoginHint: Boolean, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().semantics { role = Role.Button }) {
        Column(Modifier.padding(PokeSpacing.lg), verticalArrangement = Arrangement.spacedBy(PokeSpacing.sm)) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().height(IllustrationHeight),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(card.illustration),
                        contentDescription = null,
                        modifier = Modifier.size(IllustrationSize),
                    )
                }
            }
            Text(text = card.title.asString(), style = MaterialTheme.typography.titleLarge)
            Text(
                text = card.description.asString(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            // Looks like the button, but the card is what is clicked.
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    Modifier.padding(PokeSpacing.md),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = card.actionLabel.asString(),
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            if (showsLoginHint) {
                Text(
                    text = stringResource(R.string.explore_login_required),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
