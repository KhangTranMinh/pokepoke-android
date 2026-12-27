package com.khangtm.pokepoke.feature.credit.impl.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.credit.impl.presentation.components.BalanceCard
import com.khangtm.pokepoke.feature.credit.impl.presentation.components.HistoryReachEndEffect
import com.khangtm.pokepoke.feature.credit.impl.presentation.components.historyItems
import com.khangtm.pokepoke.ui.designsystem.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.designsystem.PokeTopAppBar
import com.khangtm.pokepoke.ui.translation.R

/** One list: balance, the top-up part ([topUp], when there is one), history. */
@Composable
internal fun CreditScreen(
    state: CreditUiState,
    onAction: (CreditUiAction) -> Unit,
    modifier: Modifier = Modifier,
    topUp: (@Composable () -> Unit)? = null,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PokeTopAppBar(
                title = stringResource(R.string.credit_title),
                subtitle = topUp?.let { stringResource(R.string.payment_simulated_subtitle) },
                onBack = { onAction(CreditUiAction.Back) },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            val listState = rememberLazyListState()
            val history = state.history
            if (history is CreditHistoryContent.Items) {
                HistoryReachEndEffect(listState, history.entries.size) { onAction(CreditUiAction.ReachEnd) }
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.widthIn(max = PokeSizes.maxContentWidth).fillMaxSize(),
                contentPadding = PaddingValues(vertical = PokeSpacing.md),
            ) {
                state.balance?.let { item(key = "balance") { BalanceCard(it) } }
                topUp?.let {
                    item(key = "topup") { Box(Modifier.padding(top = PokeSpacing.lg)) { it() } }
                }
                history?.let { historyItems(it, onAction) }
            }
        }
    }
}
