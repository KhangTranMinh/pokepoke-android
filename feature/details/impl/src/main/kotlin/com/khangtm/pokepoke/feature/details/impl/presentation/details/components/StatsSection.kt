package com.khangtm.pokepoke.feature.details.impl.presentation.details.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonDetail
import com.khangtm.pokepoke.ui.designsystem.PokeCard
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

private const val MAX_STAT = 255f

private val StatLabelWidth = 120.dp

private val StatValueWidth = 40.dp

@Composable
internal fun StatsSection(detail: PokemonDetail) {
    Section(stringResource(R.string.details_section_stats)) {
        PokeCard(onClick = null, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(PokeSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(PokeSpacing.sm),
            ) {
                detail.stats.forEach { stat ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(stat.type.labelRes()),
                            modifier = Modifier.width(StatLabelWidth),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = stat.baseValue.toString(),
                            modifier = Modifier.width(StatValueWidth),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        LinearProgressIndicator(
                            progress = { stat.baseValue / MAX_STAT },
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}
