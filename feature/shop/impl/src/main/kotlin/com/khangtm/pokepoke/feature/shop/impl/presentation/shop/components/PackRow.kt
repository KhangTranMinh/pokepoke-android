package com.khangtm.pokepoke.feature.shop.impl.presentation.shop.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.feature.shop.impl.presentation.components.countText
import com.khangtm.pokepoke.feature.shop.impl.presentation.components.priceText
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R
import com.khangtm.pokepoke.feature.shop.impl.domain.model.CreditPack

private val ProgressSize = 24.dp

/** One pack: a whole card to press. Text is stacked, so a large font only makes it taller. */
@Composable
internal fun PackRow(pack: CreditPack, isBuying: Boolean, enabled: Boolean, onBuy: () -> Unit) {
    Card(
        onClick = onBuy,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().padding(horizontal = PokeSpacing.lg),
    ) {
        Column(Modifier.padding(PokeSpacing.lg)) {
            Text(
                text = stringResource(R.string.shop_pack_credits, countText(pack.credits)),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = priceText(pack.priceVnd),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            if (isBuying) CircularProgressIndicator(Modifier.size(ProgressSize), strokeWidth = 2.dp)
        }
    }
}
