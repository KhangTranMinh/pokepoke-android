package com.khangtm.pokepoke.feature.details.impl.presentation.details.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.business.domain.pokemon.PokemonFormat
import com.khangtm.pokepoke.business.domain.pokemon.model.PokemonDetail
import com.khangtm.pokepoke.ui.common.RemoteImage
import com.khangtm.pokepoke.ui.designsystem.PokeChip
import com.khangtm.pokepoke.ui.designsystem.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing

private val HeaderAlpha = 0.2f

@Composable
internal fun Header(detail: PokemonDetail) {
    val base = detail.types.firstOrNull()?.color() ?: MaterialTheme.colorScheme.surfaceContainer
    val shape = MaterialTheme.shapes.extraLarge.copy(topStart = CornerSize(0.dp), topEnd = CornerSize(0.dp))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(base.copy(alpha = HeaderAlpha))
            .padding(PokeSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PokeSpacing.xs),
    ) {
        RemoteImage(
            url = detail.summary.imageUrl,
            contentDescription = null,
            modifier = Modifier.size(PokeSizes.detailImage),
        )
        Text(
            text = PokemonFormat.displayId(detail.summary.id),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = PokemonFormat.displayName(detail.summary.name),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(PokeSpacing.sm)) {
            detail.types.forEach { type ->
                val color = type.color()
                PokeChip(
                    text = stringResource(type.labelRes()),
                    containerColor = color,
                    contentColor = color.contentColor(),
                )
            }
        }
    }
}
