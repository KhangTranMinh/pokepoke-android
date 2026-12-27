package com.khangtm.pokepoke.feature.payment.impl.presentation.transactions

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.payment.impl.presentation.transactions.components.TransactionList
import com.khangtm.pokepoke.ui.common.ErrorState
import com.khangtm.pokepoke.ui.common.LoadingState
import com.khangtm.pokepoke.ui.common.MessageEffect
import com.khangtm.pokepoke.ui.designsystem.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.PokeTopAppBar
import com.khangtm.pokepoke.ui.translation.R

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
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PokeTopAppBar(
                title = stringResource(R.string.payment_transactions_title),
                subtitle = stringResource(R.string.payment_simulated_subtitle),
                onBack = { onAction(TransactionsUiAction.Back) },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.widthIn(max = PokeSizes.maxContentWidth).fillMaxSize()) {
                when (val content = state.content) {
                    TransactionsContent.Loading -> LoadingState()
                    is TransactionsContent.Error ->
                        ErrorState(error = content.error, onRetry = { onAction(TransactionsUiAction.Retry) })
                    else -> TransactionList(content, state.isRefreshing, onAction)
                }
            }
        }
    }
}
