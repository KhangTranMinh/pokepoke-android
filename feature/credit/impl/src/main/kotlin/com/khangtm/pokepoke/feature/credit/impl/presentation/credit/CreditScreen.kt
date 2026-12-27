package com.khangtm.pokepoke.feature.credit.impl.presentation.credit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.credit.impl.presentation.credit.components.BalanceCard
import com.khangtm.pokepoke.ui.designsystem.component.PokeListItem
import com.khangtm.pokepoke.ui.designsystem.component.PokeTopAppBar
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** One list: balance, the top-up part ([topUp], when there is one), the row to the history. */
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
            LazyColumn(
                modifier = Modifier.widthIn(max = PokeSizes.maxContentWidth).fillMaxSize(),
                contentPadding = PaddingValues(vertical = PokeSpacing.md),
            ) {
                state.balance?.let { item(key = "balance") { BalanceCard(it) } }
                topUp?.let {
                    item(key = "topup") { Box(Modifier.padding(top = PokeSpacing.lg)) { it() } }
                }
                if (state.showsHistory) {
                    item(key = "history") {
                        PokeListItem(
                            headline = stringResource(R.string.credit_history_title),
                            modifier = Modifier.padding(top = PokeSpacing.lg),
                            leadingIcon = PokeIcons.Transactions,
                            trailing = { Icon(PokeIcons.Forward, contentDescription = null) },
                            onClick = { onAction(CreditUiAction.OpenHistory) },
                        )
                    }
                }
            }
        }
    }
}
