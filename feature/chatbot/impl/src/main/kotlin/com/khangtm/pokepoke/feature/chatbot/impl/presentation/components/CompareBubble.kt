package com.khangtm.pokepoke.feature.chatbot.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import com.khangtm.pokepoke.business.pokemon.api.PokemonFormat
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotBubble
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotCompareSide
import com.khangtm.pokepoke.ui.designsystem.component.PokeCard
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.pokemonHeight
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.pokemonWeight
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.statLabelRes
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** Placeholder for a stat one side lacks; not a translatable word. */
private const val NO_VALUE = "—"

private const val STACK_FONT_SCALE = 1.5f

/** Two Pokémon side by side, value against value. Nothing is highlighted: it does not say which one wins. */
@Composable
internal fun CompareBubble(bubble: ChatbotBubble.Compare, onOpen: (Int) -> Unit, modifier: Modifier = Modifier) {
    val left = bubble.left
    val right = bubble.right
    PokeCard(onClick = null, modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(PokeSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(PokeSpacing.sm),
        ) {
            // With very large text a name does not fit half the width: one above the other then.
            if (LocalDensity.current.fontScale >= STACK_FONT_SCALE) {
                Side(left, onOpen, Modifier.fillMaxWidth())
                Side(right, onOpen, Modifier.fillMaxWidth())
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(PokeSpacing.sm)) {
                    Side(left, onOpen, Modifier.weight(1f))
                    Side(right, onOpen, Modifier.weight(1f))
                }
            }
            val names = PokemonFormat.displayName(left.pokemon.summary.name) to
                PokemonFormat.displayName(right.pokemon.summary.name)
            (left.stats + right.stats).map { it.type }.distinct().forEach { type ->
                CompareRow(
                    label = stringResource(statLabelRes(type.key)),
                    names = names,
                    left = left.stats.firstOrNull { it.type == type }?.baseValue?.toString() ?: NO_VALUE,
                    right = right.stats.firstOrNull { it.type == type }?.baseValue?.toString() ?: NO_VALUE,
                )
            }
            CompareRow(
                stringResource(R.string.chatbot_compare_total), names, left.total.toString(), right.total.toString(),
            )
            CompareRow(
                stringResource(R.string.details_height), names,
                pokemonHeight(left.heightDecimeters), pokemonHeight(right.heightDecimeters),
            )
            CompareRow(
                stringResource(R.string.details_weight), names,
                pokemonWeight(left.weightHectograms), pokemonWeight(right.weightHectograms),
            )
        }
    }
}

@Composable
private fun Side(side: ChatbotCompareSide, onOpen: (Int) -> Unit, modifier: Modifier) {
    PokemonTile(side.pokemon, side.pokemon.summary.thumbnailUrl, PokeSizes.cardImage, onOpen, modifier)
}

/** The label above the two values; TalkBack reads the row as one, with the names. */
@Composable
private fun CompareRow(label: String, names: Pair<String, String>, left: String, right: String) {
    val spoken = stringResource(R.string.chatbot_compare_row, label, names.first, left, names.second, right)
    Column(
        modifier = Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = spoken },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalDivider(Modifier.padding(bottom = PokeSpacing.xs))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Row {
            listOf(left, right).forEach {
                Text(it, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            }
        }
    }
}
