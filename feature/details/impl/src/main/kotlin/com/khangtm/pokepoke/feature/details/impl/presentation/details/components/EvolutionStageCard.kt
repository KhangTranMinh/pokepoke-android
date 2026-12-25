package com.khangtm.pokepoke.feature.details.impl.presentation.details.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.business.domain.pokemon.PokemonFormat
import com.khangtm.pokepoke.business.domain.pokemon.model.EvolutionStage
import com.khangtm.pokepoke.ui.common.RemoteImage
import com.khangtm.pokepoke.ui.designsystem.PokeCard
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing

private val EvolutionImageSize = 64.dp

private val CurrentStageBorder = 2.dp

@Composable
internal fun EvolutionStageCard(stage: EvolutionStage, isCurrent: Boolean, onOpen: (Int) -> Unit) {
    val shape = MaterialTheme.shapes.large
    val border = if (isCurrent) Modifier.border(CurrentStageBorder, MaterialTheme.colorScheme.primary, shape) else Modifier
    PokeCard(onClick = { onOpen(stage.pokemon.id) }, modifier = border) {
        Row(
            modifier = Modifier.padding(PokeSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PokeSpacing.md),
        ) {
            RemoteImage(
                url = stage.pokemon.thumbnailUrl,
                contentDescription = null,
                modifier = Modifier.size(EvolutionImageSize),
            )
            Column(Modifier.padding(end = PokeSpacing.md)) {
                Text(
                    text = PokemonFormat.displayId(stage.pokemon.id),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = PokemonFormat.displayName(stage.pokemon.name),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}
