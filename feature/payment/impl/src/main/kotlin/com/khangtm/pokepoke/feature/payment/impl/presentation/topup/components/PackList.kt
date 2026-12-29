package com.khangtm.pokepoke.feature.payment.impl.presentation.topup.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.khangtm.pokepoke.feature.payment.impl.domain.model.CreditPack
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.countText
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.priceText
import com.khangtm.pokepoke.ui.designsystem.icon.CreditIcon
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

private val ProgressSize = 24.dp

private const val DISABLED_ALPHA = 0.38f

/** The packs as one card, a row each. */
@Composable
internal fun PackList(packs: List<CreditPack>, buyingProductId: String?, enabled: Boolean, onBuy: (CreditPack) -> Unit) {
    Card(Modifier.fillMaxWidth().padding(horizontal = PokeSpacing.lg)) {
        Column {
            packs.forEachIndexed { index, pack ->
                if (index > 0) HorizontalDivider(Modifier.padding(horizontal = PokeSpacing.lg))
                PackRow(pack, buyingProductId == pack.id, enabled, onBuy = { onBuy(pack) })
            }
        }
    }
}

/** The whole row is pressed. The price moves under the credits when the two do not fit side by side. */
@Composable
private fun PackRow(pack: CreditPack, isBuying: Boolean, enabled: Boolean, onBuy: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, role = Role.Button, onClick = onBuy)
            .padding(PokeSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(PokeSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val faded = if (enabled || isBuying) Modifier else Modifier.alpha(DISABLED_ALPHA)
        CreditIcon(faded)
        FlowRow(
            modifier = faded.weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.payment_pack_credits, countText(pack.credits)),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(end = PokeSpacing.md),
            )
            Text(
                text = priceText(pack.priceVnd),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        if (isBuying) CircularProgressIndicator(Modifier.size(ProgressSize), strokeWidth = 2.dp)
    }
}
