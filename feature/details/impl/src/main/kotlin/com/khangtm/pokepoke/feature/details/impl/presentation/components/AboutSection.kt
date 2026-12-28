package com.khangtm.pokepoke.feature.details.impl.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonDetail
import com.khangtm.pokepoke.ui.designsystem.component.PokeCard
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.pokemonHeight
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.pokemonWeight
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun AboutSection(detail: PokemonDetail) {
    Section(stringResource(R.string.details_section_about)) {
        PokeCard(onClick = null, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(PokeSpacing.lg)) {
                AboutItem(
                    label = stringResource(R.string.details_height),
                    value = pokemonHeight(detail.heightDecimeters),
                    modifier = Modifier.weight(1f),
                )
                AboutItem(
                    label = stringResource(R.string.details_weight),
                    value = pokemonWeight(detail.weightHectograms),
                    modifier = Modifier.weight(1f),
                )
                AboutItem(
                    label = stringResource(R.string.details_base_exp),
                    value = detail.baseExperience?.toString() ?: NO_VALUE,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** Placeholder for a missing number; not a translatable word. */
private const val NO_VALUE = "—"

@Composable
private fun AboutItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleMedium)
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
