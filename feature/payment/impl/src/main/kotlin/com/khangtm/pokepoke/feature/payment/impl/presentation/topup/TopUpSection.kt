package com.khangtm.pokepoke.feature.payment.impl.presentation.topup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.payment.impl.presentation.components.LoadErrorCard
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.components.ProcessingLine
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.isProcessingOn
import com.khangtm.pokepoke.feature.payment.impl.presentation.topup.components.PackList
import com.khangtm.pokepoke.ui.designsystem.component.PokeSectionHeader
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** The payment being processed, then the packs under their header while they are on sale. */
@Composable
internal fun TopUpSection(state: TopUpUiState, onAction: (TopUpUiAction) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(PokeSpacing.md)) {
        if (state.payment.isProcessingOn(plans = false)) ProcessingLine()
        if (!state.isEnabled) return@Column
        PokeSectionHeader(stringResource(R.string.payment_top_up_title))
        when (val packs = state.packs) {
            TopUpPacks.Loading -> Box(
                Modifier.fillMaxWidth().padding(PokeSpacing.xl),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            is TopUpPacks.Error -> LoadErrorCard(stringResource(R.string.payment_load_failed), packs.error) {
                onAction(TopUpUiAction.Reload)
            }
            is TopUpPacks.Loaded -> if (packs.packs.isEmpty()) {
                Text(stringResource(R.string.payment_empty), Modifier.padding(horizontal = PokeSpacing.lg))
            } else {
                PackList(
                    packs = packs.packs,
                    buyingProductId = state.payment.buyingProductId,
                    enabled = state.payment.canBuy,
                    onBuy = { onAction(TopUpUiAction.Payment(PaymentUiAction.Buy(it.id, it.credits))) },
                )
            }
        }
    }
}
