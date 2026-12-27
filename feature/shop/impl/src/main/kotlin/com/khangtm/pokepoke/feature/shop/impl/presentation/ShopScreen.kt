package com.khangtm.pokepoke.feature.shop.impl.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.ui.common.asString
import com.khangtm.pokepoke.ui.common.messageText
import com.khangtm.pokepoke.ui.designsystem.PokeSecondaryButton
import com.khangtm.pokepoke.ui.designsystem.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.designsystem.PokeTopAppBar
import com.khangtm.pokepoke.ui.translation.R
import com.khangtm.pokepoke.feature.shop.impl.presentation.components.PackRow
import com.khangtm.pokepoke.feature.shop.impl.presentation.components.PaymentCard
import com.khangtm.pokepoke.feature.shop.impl.presentation.components.PaymentResult
import com.khangtm.pokepoke.feature.shop.impl.presentation.components.PendingPaymentStatus
import com.khangtm.pokepoke.feature.shop.impl.presentation.components.countText

@Composable
internal fun ShopScreen(state: ShopUiState, onAction: (ShopUiAction) -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PokeTopAppBar(title = stringResource(R.string.shop_title), onBack = { onAction(ShopUiAction.Back) })
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = PokeSizes.maxContentWidth).fillMaxSize(),
                contentPadding = PaddingValues(vertical = PokeSpacing.md),
                verticalArrangement = Arrangement.spacedBy(PokeSpacing.md),
            ) {
                item(key = "simulated") {
                    Text(
                        text = stringResource(R.string.shop_simulated),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = PokeSpacing.lg),
                    )
                }
                state.balance?.let { balance ->
                    item(key = "balance") {
                        val count = countText(balance.balance)
                        Text(
                            text = if (balance.isStale) {
                                stringResource(R.string.shop_balance_stale, count)
                            } else {
                                stringResource(R.string.shop_balance, count)
                            },
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = PokeSpacing.lg),
                        )
                    }
                }
                state.progress.result?.let { item(key = "result") { PaymentResult(it, onAction) } }
                if (state.progress.pending != null) {
                    item(key = "pending") { PendingPaymentStatus(state, onAction) }
                }
                state.failure?.let { failure ->
                    item(key = "failure") {
                        PaymentCard(stringResource(R.string.shop_purchase_failed)) {
                            Text(failure.error.messageText().asString())
                            PokeSecondaryButton(
                                text = stringResource(R.string.ui_retry),
                                onClick = { onAction(ShopUiAction.RetryPurchase) },
                                enabled = state.canBuy,
                            )
                            PokeSecondaryButton(
                                text = stringResource(R.string.designsystem_cancel),
                                onClick = { onAction(ShopUiAction.DismissFailure) },
                            )
                        }
                    }
                }
                when (val packs = state.packs) {
                    ShopPacks.Loading -> item(key = "loading") {
                        Box(Modifier.fillMaxWidth().padding(PokeSpacing.xl), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is ShopPacks.Error -> item(key = "error") {
                        PaymentCard(stringResource(R.string.shop_load_failed)) {
                            Text(packs.error.messageText().asString())
                            PokeSecondaryButton(
                                text = stringResource(R.string.ui_retry),
                                onClick = { onAction(ShopUiAction.Reload) },
                            )
                        }
                    }
                    is ShopPacks.Loaded -> if (packs.packs.isEmpty()) {
                        item(key = "empty") {
                            Text(stringResource(R.string.shop_empty), Modifier.padding(horizontal = PokeSpacing.lg))
                        }
                    } else {
                        items(packs.packs, key = { it.id }) { pack ->
                            PackRow(
                                pack = pack,
                                isBuying = state.buyingProductId == pack.id,
                                enabled = state.canBuy,
                                onBuy = { onAction(ShopUiAction.Buy(pack.id)) },
                            )
                        }
                    }
                }
            }
        }
    }
}
