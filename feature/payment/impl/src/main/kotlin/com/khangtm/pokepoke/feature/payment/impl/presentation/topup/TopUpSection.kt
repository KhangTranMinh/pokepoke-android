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
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.components.PaymentCard
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.components.PaymentSections
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.hasSections
import com.khangtm.pokepoke.feature.payment.impl.presentation.topup.components.PackList
import com.khangtm.pokepoke.ui.designsystem.component.PokeSecondaryButton
import com.khangtm.pokepoke.ui.designsystem.component.PokeSectionHeader
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.state.asString
import com.khangtm.pokepoke.ui.state.messageText
import com.khangtm.pokepoke.ui.translation.R

/** The news about a payment, then the packs under their header while they are on sale. */
@Composable
internal fun TopUpSection(state: TopUpUiState, onAction: (TopUpUiAction) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(PokeSpacing.md)) {
        if (state.payment.hasSections(plans = false)) {
            PaymentSections(state.payment, plans = false) { onAction(TopUpUiAction.Payment(it)) }
        }
        if (!state.isEnabled) return@Column
        PokeSectionHeader(stringResource(R.string.payment_top_up_title))
        when (val packs = state.packs) {
            TopUpPacks.Loading -> Box(
                Modifier.fillMaxWidth().padding(PokeSpacing.xl),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            is TopUpPacks.Error -> PaymentCard(stringResource(R.string.payment_load_failed)) {
                Text(packs.error.messageText().asString())
                PokeSecondaryButton(
                    text = stringResource(R.string.ui_retry),
                    onClick = { onAction(TopUpUiAction.Reload) },
                )
            }
            is TopUpPacks.Loaded -> if (packs.packs.isEmpty()) {
                Text(stringResource(R.string.payment_empty), Modifier.padding(horizontal = PokeSpacing.lg))
            } else {
                PackList(
                    packs = packs.packs,
                    buyingProductId = state.payment.buyingProductId,
                    enabled = state.payment.canBuy,
                    onBuy = { onAction(TopUpUiAction.Payment(PaymentUiAction.Buy(it))) },
                )
            }
        }
    }
}
