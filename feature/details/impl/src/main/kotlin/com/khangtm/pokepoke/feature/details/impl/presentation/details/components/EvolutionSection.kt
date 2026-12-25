package com.khangtm.pokepoke.feature.details.impl.presentation.details.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.business.domain.pokemon.PokemonFormat
import com.khangtm.pokepoke.business.domain.pokemon.model.EvolutionCondition
import com.khangtm.pokepoke.business.domain.pokemon.model.EvolutionStage
import com.khangtm.pokepoke.business.domain.pokemon.model.EvolutionTrigger
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

private val EvolutionIndent = 24.dp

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
            EvolutionNode(root, currentId, depth = 0, onOpen = onOpen)
        }
    }
}

/** A stage, then each of its evolutions below it (branches stack vertically, indented by depth). */
@Composable
private fun EvolutionNode(stage: EvolutionStage, currentId: Int, depth: Int, onOpen: (Int) -> Unit) {
    Column(
        modifier = Modifier.padding(start = EvolutionIndent * depth.coerceAtMost(MAX_INDENT_DEPTH)),
        verticalArrangement = Arrangement.spacedBy(PokeSpacing.sm),
    ) {
        EvolutionStageCard(stage, isCurrent = stage.pokemon.id == currentId, onOpen = onOpen)
        stage.evolvesTo.forEach { next ->
            Row(
                modifier = Modifier.padding(start = PokeSpacing.lg),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PokeSpacing.sm),
            ) {
                Icon(
                    imageVector = PokeIcons.Forward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = next.condition.text(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            EvolutionNode(next, currentId, depth + 1, onOpen)
        }
    }
}

private const val MAX_INDENT_DEPTH = 3

@Composable
internal fun EvolutionCondition?.text(): String {
    val level = this?.minLevel
    val item = this?.item
    return when {
        this == null -> stringResource(R.string.details_evo_other)
        trigger == EvolutionTrigger.LEVEL_UP && level != null -> stringResource(R.string.details_evo_level, level)
        trigger == EvolutionTrigger.USE_ITEM && item != null ->
            stringResource(R.string.details_evo_item, PokemonFormat.displayName(item))
        trigger == EvolutionTrigger.TRADE -> stringResource(R.string.details_evo_trade)
        else -> stringResource(R.string.details_evo_other)
    }
}
