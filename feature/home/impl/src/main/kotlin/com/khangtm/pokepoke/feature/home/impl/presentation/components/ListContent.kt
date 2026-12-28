package com.khangtm.pokepoke.feature.home.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.khangtm.pokepoke.feature.home.impl.presentation.HomeUiAction
import com.khangtm.pokepoke.feature.home.impl.presentation.HomeUiState
import com.khangtm.pokepoke.feature.home.impl.presentation.InitialLoad
import com.khangtm.pokepoke.ui.designsystem.component.LocalShellOverlayPadding
import com.khangtm.pokepoke.ui.designsystem.component.state.ErrorState
import com.khangtm.pokepoke.ui.designsystem.component.state.LoadMoreFooter
import com.khangtm.pokepoke.ui.designsystem.component.state.LoadingState
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing

/** The list asks for the next page when the last visible item is within this many items of the end. */
private const val PREFETCH_DISTANCE = 6

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ListContent(state: HomeUiState, onAction: (HomeUiAction) -> Unit) {
    when (val load = state.initialLoad) {
        InitialLoad.Loading -> LoadingState()
        is InitialLoad.Error -> ErrorState(error = load.error, onRetry = { onAction(HomeUiAction.Retry) })
        InitialLoad.Done -> PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { onAction(HomeUiAction.Refresh) },
            modifier = Modifier.fillMaxSize(),
        ) {
            val gridState = rememberLazyGridState()
            ReachEndEffect(gridState, itemCount = state.items.size, onReachEnd = { onAction(HomeUiAction.ReachEnd) })
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Adaptive(PokeSizes.gridMinCellWidth),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = PokeSpacing.lg,
                    top = PokeSpacing.sm,
                    end = PokeSpacing.lg,
                    bottom = PokeSpacing.sm + LocalShellOverlayPadding.current,
                ),
                horizontalArrangement = Arrangement.spacedBy(PokeSpacing.md),
                verticalArrangement = Arrangement.spacedBy(PokeSpacing.md),
            ) {
                items(state.items, key = { it.id }) { pokemon ->
                    PokemonCard(pokemon, onClick = { onAction(HomeUiAction.OpenDetails(pokemon.id)) })
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    LoadMoreFooter(state.loadMore, onRetry = { onAction(HomeUiAction.RetryLoadMore) })
                }
            }
        }
    }
}

@Composable
private fun ReachEndEffect(gridState: LazyGridState, itemCount: Int, onReachEnd: () -> Unit) {
    val nearEnd by remember(gridState, itemCount) {
        derivedStateOf {
            val last = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            itemCount > 0 && last >= itemCount - PREFETCH_DISTANCE
        }
    }
    LaunchedEffect(nearEnd, itemCount) { if (nearEnd) onReachEnd() }
}
