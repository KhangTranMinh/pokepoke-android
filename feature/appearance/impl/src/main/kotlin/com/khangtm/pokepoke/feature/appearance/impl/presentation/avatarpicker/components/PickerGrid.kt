package com.khangtm.pokepoke.feature.appearance.impl.presentation.avatarpicker.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.khangtm.pokepoke.business.domain.pokemon.PokemonFormat
import com.khangtm.pokepoke.feature.appearance.impl.presentation.avatarpicker.AvatarPickerUiAction
import com.khangtm.pokepoke.feature.appearance.impl.presentation.avatarpicker.PickerContent
import com.khangtm.pokepoke.ui.designsystem.component.image.MediaCard
import com.khangtm.pokepoke.ui.designsystem.component.state.LoadMoreFooter
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.state.LoadMoreState

/** The next page is asked for when the last visible card is within this many cards of the end. */
private const val PREFETCH_DISTANCE = 6

@Composable
internal fun PickerGrid(
    content: PickerContent.Items,
    loadMore: LoadMoreState,
    onAction: (AvatarPickerUiAction) -> Unit,
    onPick: (Int?) -> Unit,
) {
    val gridState = rememberLazyGridState()
    val nearEnd by remember(gridState, content.items.size) {
        derivedStateOf {
            val last = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            content.items.isNotEmpty() && last >= content.items.size - PREFETCH_DISTANCE
        }
    }
    LaunchedEffect(nearEnd, content.items.size) {
        if (nearEnd && !content.isSearch) onAction(AvatarPickerUiAction.ReachEnd)
    }
    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Adaptive(PokeSizes.gridMinCellWidth),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = PokeSpacing.lg, vertical = PokeSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(PokeSpacing.md),
        verticalArrangement = Arrangement.spacedBy(PokeSpacing.md),
    ) {
        items(content.items, key = { it.id }) { pokemon ->
            MediaCard(
                title = PokemonFormat.displayName(pokemon.name),
                overline = PokemonFormat.displayId(pokemon.id),
                imageUrl = pokemon.imageUrl,
                onClick = { onPick(pokemon.id) },
            )
        }
        if (!content.isSearch) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                LoadMoreFooter(loadMore, onRetry = { onAction(AvatarPickerUiAction.RetryLoadMore) })
            }
        }
    }
}
