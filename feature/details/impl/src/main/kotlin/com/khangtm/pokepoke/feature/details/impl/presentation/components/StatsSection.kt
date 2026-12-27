package com.khangtm.pokepoke.feature.details.impl.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonDetail
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.StatBar
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.StatsCard
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun StatsSection(detail: PokemonDetail) {
    Section(stringResource(R.string.details_section_stats)) {
        StatsCard(detail.stats.map { StatBar(it.type.key, it.baseValue) })
    }
}
