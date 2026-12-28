package com.khangtm.pokepoke.ui.designsystem.component.pokemon

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.ui.designsystem.component.PokeCard
import com.khangtm.pokepoke.ui.designsystem.component.image.RemoteImage
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/**
 * A stage of an evolution chain, ready to draw: [number] and [name] are already formatted. [step] is what leads to it
 * (null at the root or when unknown).
 */
data class EvolutionNode(
    val id: Int,
    val number: String,
    val name: String,
    val imageUrl: String,
    val step: EvolutionStep?,
    val evolvesTo: List<EvolutionNode>,
)

/** [trigger] is the PokeAPI key (`level-up`, `use-item`, `trade`, ...); [itemName] is already formatted. */
data class EvolutionStep(val trigger: String, val minLevel: Int?, val itemName: String?)

private val EvolutionIndent = 24.dp

private val EvolutionImageSize = 64.dp

private val CurrentStageBorder = 2.dp

private const val MAX_INDENT_DEPTH = 3

/** A stage, then each of its evolutions below it (branches stack vertically, indented by depth). */
@Composable
fun EvolutionTree(root: EvolutionNode, currentId: Int?, onOpen: (Int) -> Unit, modifier: Modifier = Modifier) {
    EvolutionBranch(root, currentId, depth = 0, onOpen = onOpen, modifier = modifier)
}

@Composable
private fun EvolutionBranch(
    node: EvolutionNode,
    currentId: Int?,
    depth: Int,
    onOpen: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(start = EvolutionIndent * depth.coerceAtMost(MAX_INDENT_DEPTH)),
        verticalArrangement = Arrangement.spacedBy(PokeSpacing.sm),
    ) {
        EvolutionStageCard(node, isCurrent = node.id == currentId, onOpen = onOpen)
        node.evolvesTo.forEach { next ->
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
                    text = next.step.text(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            EvolutionBranch(next, currentId, depth + 1, onOpen)
        }
    }
}

@Composable
private fun EvolutionStageCard(node: EvolutionNode, isCurrent: Boolean, onOpen: (Int) -> Unit) {
    val shape = MaterialTheme.shapes.large
    val border = if (isCurrent) Modifier.border(CurrentStageBorder, MaterialTheme.colorScheme.primary, shape) else Modifier
    PokeCard(onClick = { onOpen(node.id) }, modifier = border) {
        Row(
            modifier = Modifier.padding(PokeSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PokeSpacing.md),
        ) {
            RemoteImage(url = node.imageUrl, contentDescription = null, modifier = Modifier.size(EvolutionImageSize))
            Column(Modifier.padding(end = PokeSpacing.md)) {
                Text(
                    text = node.number,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(text = node.name, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun EvolutionStep?.text(): String {
    val level = this?.minLevel
    val item = this?.itemName
    return when {
        this == null -> stringResource(R.string.details_evo_other)
        trigger == "level-up" && level != null -> stringResource(R.string.details_evo_level, level)
        trigger == "use-item" && item != null -> stringResource(R.string.details_evo_item, item)
        trigger == "trade" -> stringResource(R.string.details_evo_trade)
        else -> stringResource(R.string.details_evo_other)
    }
}
