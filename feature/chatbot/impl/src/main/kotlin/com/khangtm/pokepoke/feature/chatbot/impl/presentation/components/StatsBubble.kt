package com.khangtm.pokepoke.feature.chatbot.impl.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.business.pokemon.api.PokemonFormat
import com.khangtm.pokepoke.feature.chatbot.impl.domain.model.ChatbotBubble
import com.khangtm.pokepoke.ui.designsystem.component.image.RemoteImage
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.PokemonTypeChip
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.StatBar
import com.khangtm.pokepoke.ui.designsystem.component.pokemon.StatsCard
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

private val HeaderImage = 64.dp

/** The stat bars of Details, with who they belong to above and the total below. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StatsBubble(bubble: ChatbotBubble.Stats, onOpen: (Int) -> Unit, modifier: Modifier = Modifier) {
    val summary = bubble.pokemon.summary
    StatsCard(
        stats = bubble.stats.map { StatBar(it.type.key, it.baseValue) },
        modifier = modifier,
        header = {
            Row(
                modifier = Modifier.fillMaxWidth().clickable(role = Role.Button) { onOpen(summary.id) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PokeSpacing.md),
            ) {
                RemoteImage(url = summary.thumbnailUrl, contentDescription = null, modifier = Modifier.size(HeaderImage))
                Column(verticalArrangement = Arrangement.spacedBy(PokeSpacing.xs)) {
                    Text(PokemonFormat.displayName(summary.name), style = MaterialTheme.typography.titleMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(PokeSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(PokeSpacing.xs),
                    ) {
                        bubble.pokemon.types.forEach { PokemonTypeChip(it.key) }
                    }
                }
            }
        },
        footer = {
            Text(stringResource(R.string.chatbot_total, bubble.total), style = MaterialTheme.typography.titleMedium)
        },
    )
}
