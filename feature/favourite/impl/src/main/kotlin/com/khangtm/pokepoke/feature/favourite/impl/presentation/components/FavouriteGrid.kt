package com.khangtm.pokepoke.feature.favourite.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.business.domain.pokemon.PokemonFormat
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.feature.favourite.impl.presentation.FavouriteUiAction
import com.khangtm.pokepoke.ui.designsystem.component.LocalShellOverlayPadding
import com.khangtm.pokepoke.ui.designsystem.component.image.MediaCard
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun FavouriteGrid(items: List<PokemonSummary>, onAction: (FavouriteUiAction) -> Unit) {
    LazyVerticalGrid(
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
        items(items, key = { it.id }) { pokemon ->
            MediaCard(
                title = PokemonFormat.displayName(pokemon.name),
                overline = PokemonFormat.displayId(pokemon.id),
                imageUrl = pokemon.thumbnailUrl,
                onClick = { onAction(FavouriteUiAction.OpenDetails(pokemon.id)) },
                action = {
                    IconButton(onClick = { onAction(FavouriteUiAction.Remove(pokemon.id)) }) {
                        Icon(
                            imageVector = PokeIcons.Delete,
                            contentDescription = stringResource(R.string.favourite_remove),
                        )
                    }
                },
            )
        }
    }
}
