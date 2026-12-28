package com.khangtm.pokepoke.ui.designsystem.component.pokemon

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.ui.designsystem.component.PokeCard
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** One base stat: [key] is the PokeAPI name, e.g. `special-attack`. */
data class StatBar(val key: String, val value: Int)

private const val MAX_STAT = 255f

private val StatLabelWidth = 120.dp

private val StatValueWidth = 40.dp

@StringRes
fun statLabelRes(statKey: String): Int = when (statKey) {
    "hp" -> R.string.details_stat_hp
    "attack" -> R.string.details_stat_attack
    "defense" -> R.string.details_stat_defense
    "special-attack" -> R.string.details_stat_special_attack
    "special-defense" -> R.string.details_stat_special_defense
    "speed" -> R.string.details_stat_speed
    else -> R.string.details_stat_unknown
}

/** A card of stat bars, with optional content above and below them. */
@Composable
fun StatsCard(
    stats: List<StatBar>,
    modifier: Modifier = Modifier,
    header: @Composable ColumnScope.() -> Unit = {},
    footer: @Composable ColumnScope.() -> Unit = {},
) {
    PokeCard(onClick = null, modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(PokeSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(PokeSpacing.sm),
        ) {
            header()
            stats.forEach { stat ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(statLabelRes(stat.key)),
                        modifier = Modifier.width(StatLabelWidth),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stat.value.toString(),
                        modifier = Modifier.width(StatValueWidth),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    LinearProgressIndicator(
                        progress = { stat.value / MAX_STAT },
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            footer()
        }
    }
}
