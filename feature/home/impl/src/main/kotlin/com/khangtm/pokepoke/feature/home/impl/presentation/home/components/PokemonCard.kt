package com.khangtm.pokepoke.feature.home.impl.presentation.home.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.khangtm.pokepoke.business.domain.pokemon.PokemonFormat
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonSummary
import com.khangtm.pokepoke.ui.common.MediaCard

@Composable
internal fun PokemonCard(pokemon: PokemonSummary, onClick: () -> Unit, modifier: Modifier = Modifier) {
    MediaCard(
        title = PokemonFormat.displayName(pokemon.name),
        overline = PokemonFormat.displayId(pokemon.id),
        imageUrl = pokemon.thumbnailUrl,
        onClick = onClick,
        modifier = modifier,
    )
}
