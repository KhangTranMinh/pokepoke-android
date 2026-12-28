package com.khangtm.pokepoke.feature.payment.impl.presentation.transactions

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionType
import com.khangtm.pokepoke.feature.payment.impl.presentation.transactions.components.TransactionList
import com.khangtm.pokepoke.ui.designsystem.component.PokeTopAppBar
import com.khangtm.pokepoke.ui.designsystem.component.state.ErrorState
import com.khangtm.pokepoke.ui.designsystem.component.state.LoadingState
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSizes
import com.khangtm.pokepoke.ui.state.MessageEffect
import com.khangtm.pokepoke.ui.translation.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TransactionsScreen(
    state: TransactionsUiState,
    onAction: (TransactionsUiAction) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    MessageEffect(
        message = state.message,
        snackbarHostState = snackbarHostState,
        onShown = { onAction(TransactionsUiAction.MessageShown) },
    )
    // Each tab keeps where it was scrolled to.
    val listStates = TransactionType.entries.associateWith { rememberLazyListState() }
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                PokeTopAppBar(
                    title = stringResource(R.string.payment_transactions_title),
                    subtitle = stringResource(R.string.payment_simulated_subtitle),
                    onBack = { onAction(TransactionsUiAction.Back) },
                )
                PrimaryTabRow(selectedTabIndex = state.selected.ordinal) {
                    TransactionType.entries.forEach { type ->
                        Tab(
                            selected = type == state.selected,
                            onClick = { onAction(TransactionsUiAction.Select(type)) },
                            text = { Text(stringResource(type.label())) },
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.widthIn(max = PokeSizes.maxContentWidth).fillMaxSize()) {
                val type = state.selected
                val tab = state.tab(type)
                when (val content = tab.content) {
                    TransactionsContent.Loading -> LoadingState()
                    is TransactionsContent.Error ->
                        ErrorState(error = content.error, onRetry = { onAction(TransactionsUiAction.Retry(type)) })
                    else -> key(type) {
                        TransactionList(type, content, tab.isRefreshing, listStates.getValue(type), onAction)
                    }
                }
            }
        }
    }
}

@StringRes
private fun TransactionType.label(): Int = when (this) {
    TransactionType.TOPUP -> R.string.payment_tab_top_ups
    TransactionType.SUBSCRIPTION -> R.string.payment_tab_plans
}
