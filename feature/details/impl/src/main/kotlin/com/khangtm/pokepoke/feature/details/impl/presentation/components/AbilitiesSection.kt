package com.khangtm.pokepoke.feature.details.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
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
import com.khangtm.pokepoke.business.domain.pokemon.PokemonFormat
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonDetail
import com.khangtm.pokepoke.ui.designsystem.component.PokeCard
import com.khangtm.pokepoke.ui.designsystem.component.PokeChip
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun AbilitiesSection(detail: PokemonDetail) {
    Section(stringResource(R.string.details_section_abilities)) {
        PokeCard(onClick = null, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(PokeSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(PokeSpacing.sm),
            ) {
                detail.abilities.forEach { ability ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PokeSpacing.sm)) {
                        Text(text = PokemonFormat.displayName(ability.name), style = MaterialTheme.typography.bodyLarge)
                        if (ability.isHidden) {
                            PokeChip(
                                text = stringResource(R.string.details_hidden_ability),
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
            }
        }
    }
}
