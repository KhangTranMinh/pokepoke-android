package com.khangtm.pokepoke.feature.shop.impl.presentation.shop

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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.shop.impl.presentation.components.TransactionsLink
import com.khangtm.pokepoke.feature.shop.impl.presentation.components.countText
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.PaymentUiAction
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.components.PaymentCard
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.components.paymentSections
import com.khangtm.pokepoke.feature.shop.impl.presentation.shop.components.PackRow
import com.khangtm.pokepoke.ui.common.asString
import com.khangtm.pokepoke.ui.common.messageText
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.PokeListItem
import com.khangtm.pokepoke.ui.designsystem.PokeSecondaryButton
import com.khangtm.pokepoke.ui.designsystem.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.designsystem.PokeTopAppBar
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun ShopScreen(state: ShopUiState, onAction: (ShopUiAction) -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PokeTopAppBar(
                title = stringResource(R.string.shop_title),
                subtitle = stringResource(R.string.shop_simulated_subtitle),
                onBack = { onAction(ShopUiAction.Back) },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = PokeSizes.maxContentWidth).fillMaxSize(),
                contentPadding = PaddingValues(vertical = PokeSpacing.md),
                verticalArrangement = Arrangement.spacedBy(PokeSpacing.md),
            ) {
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
                paymentSections(state.payment) { onAction(ShopUiAction.Payment(it)) }
                if (state.showSubscription) {
                    item(key = "subscription") {
                        PokeListItem(
                            headline = stringResource(R.string.shop_subscription_title),
                            leadingIcon = PokeIcons.Subscription,
                            trailing = { Icon(PokeIcons.Forward, contentDescription = null) },
                            onClick = { onAction(ShopUiAction.OpenSubscription) },
                        )
                    }
                }
                item(key = "transactions") {
                    TransactionsLink { onAction(ShopUiAction.OpenTransactions) }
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
                                isBuying = state.payment.buyingProductId == pack.id,
                                enabled = state.payment.canBuy,
                                onBuy = { onAction(ShopUiAction.Payment(PaymentUiAction.Buy(pack.id))) },
                            )
                        }
                    }
                }
            }
        }
    }
}
