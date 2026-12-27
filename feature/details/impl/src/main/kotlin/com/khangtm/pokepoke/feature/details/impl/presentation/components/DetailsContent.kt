package com.khangtm.pokepoke.feature.details.impl.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonDetail
import com.khangtm.pokepoke.feature.details.impl.presentation.DetailsUiAction
import com.khangtm.pokepoke.ui.designsystem.component.state.OfflineBanner
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing

/** Width from which About / Abilities / Stats are laid out in two columns. */
private val WideBreakpoint = 600.dp

@Composable
internal fun DetailsContent(
    detail: PokemonDetail,
    isOffline: Boolean,
    onAction: (DetailsUiAction) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= WideBreakpoint
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(PokeSpacing.lg),
        ) {
            if (isOffline) item { OfflineBanner() }
            item { Header(detail) }
            if (wide) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = PokeSpacing.lg),
                        horizontalArrangement = Arrangement.spacedBy(PokeSpacing.lg),
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(PokeSpacing.lg)) {
                            AboutSection(detail)
                            AbilitiesSection(detail)
                        }
                        Column(Modifier.weight(1f)) { StatsSection(detail) }
                    }
                }
            } else {
                item { Box(Modifier.padding(horizontal = PokeSpacing.lg)) { AboutSection(detail) } }
                item { Box(Modifier.padding(horizontal = PokeSpacing.lg)) { AbilitiesSection(detail) } }
                item { Box(Modifier.padding(horizontal = PokeSpacing.lg)) { StatsSection(detail) } }
            }
            item {
                Box(Modifier.padding(horizontal = PokeSpacing.lg)) {
                    EvolutionSection(detail.evolutionChain, detail.summary.id) {
                        onAction(DetailsUiAction.OpenEvolution(it))
                    }
                }
            }
            item { Box(Modifier.size(PokeSpacing.lg)) }
        }
    }
}
