package com.khangtm.pokepoke.feature.home.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.home.impl.presentation.HomeUiAction
import com.khangtm.pokepoke.feature.home.impl.presentation.SearchResult
import com.khangtm.pokepoke.feature.home.impl.presentation.SearchUiState
import com.khangtm.pokepoke.ui.designsystem.component.LocalShellOverlayPadding
import com.khangtm.pokepoke.ui.designsystem.component.state.EmptyState
import com.khangtm.pokepoke.ui.designsystem.component.state.ErrorState
import com.khangtm.pokepoke.ui.designsystem.component.state.LoadingState
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun SearchContent(search: SearchUiState, onAction: (HomeUiAction) -> Unit) {
    when (val result = search.result) {
        SearchResult.Idle, SearchResult.Loading -> LoadingState()
        is SearchResult.Found -> LazyVerticalGrid(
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
            items(result.items, key = { it.id }) { pokemon ->
                PokemonCard(pokemon, onClick = { onAction(HomeUiAction.OpenDetails(pokemon.id)) })
            }
        }
        SearchResult.NotFound -> EmptyState(
            title = stringResource(R.string.home_search_not_found, search.query.trim()),
            icon = PokeIcons.Pokeball,
        )
        is SearchResult.Error -> ErrorState(error = result.error, onRetry = { onAction(HomeUiAction.SubmitSearch) })
    }
}
