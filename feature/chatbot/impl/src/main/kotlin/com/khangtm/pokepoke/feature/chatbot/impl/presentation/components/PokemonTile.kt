package com.khangtm.pokepoke.feature.chatbot.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.khangtm.pokepoke.business.pokemon.api.PokemonFormat
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotPokemon
import com.khangtm.pokepoke.ui.designsystem.component.PokeCard
import com.khangtm.pokepoke.ui.designsystem.component.image.RemoteImage
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.PokemonTypeChip
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing

/** Picture, number, name and types of a Pokémon; the whole card opens its details. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PokemonTile(
    pokemon: ChatbotPokemon,
    imageUrl: String,
    imageSize: Dp,
    onOpen: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    PokeCard(onClick = { onOpen(pokemon.summary.id) }, modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(PokeSpacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(PokeSpacing.xs),
        ) {
            RemoteImage(url = imageUrl, contentDescription = null, modifier = Modifier.size(imageSize))
            Text(
                text = PokemonFormat.displayId(pokemon.summary.id),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = PokemonFormat.displayName(pokemon.summary.name),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(PokeSpacing.xs, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(PokeSpacing.xs),
            ) {
                pokemon.types.forEach { PokemonTypeChip(it.key) }
            }
        }
    }
}
