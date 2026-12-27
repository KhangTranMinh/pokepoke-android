package com.khangtm.pokepoke.feature.details.impl.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.business.domain.pokemon.PokemonFormat
import com.khangtm.pokepoke.business.domain.pokemon.model.EvolutionStage
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.EvolutionNode
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.EvolutionStep
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.EvolutionTree
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun EvolutionSection(root: EvolutionStage, currentId: Int, onOpen: (Int) -> Unit) {
    Section(stringResource(R.string.details_section_evolution)) {
        if (root.evolvesTo.isEmpty()) {
            Text(
                text = stringResource(R.string.details_no_evolution),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            EvolutionTree(root.toNode(), currentId, onOpen)
        }
    }
}

private fun EvolutionStage.toNode(): EvolutionNode = EvolutionNode(
    id = pokemon.id,
    number = PokemonFormat.displayId(pokemon.id),
    name = PokemonFormat.displayName(pokemon.name),
    imageUrl = pokemon.thumbnailUrl,
    step = condition?.let {
        EvolutionStep(it.trigger.key, it.minLevel, it.item?.let(PokemonFormat::displayName))
    },
    evolvesTo = evolvesTo.map { it.toNode() },
)
