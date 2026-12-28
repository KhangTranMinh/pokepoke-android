package com.khangtm.pokepoke.feature.credit.impl.presentation.history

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
import com.khangtm.pokepoke.feature.credit.impl.presentation.history.components.HistoryList
import com.khangtm.pokepoke.ui.designsystem.component.PokeTopAppBar
import com.khangtm.pokepoke.ui.designsystem.component.state.ErrorState
import com.khangtm.pokepoke.ui.designsystem.component.state.LoadingState
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSizes
import com.khangtm.pokepoke.ui.state.MessageEffect
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun CreditHistoryScreen(
    state: CreditHistoryUiState,
    onAction: (CreditHistoryUiAction) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    MessageEffect(
        message = state.message,
        snackbarHostState = snackbarHostState,
        onShown = { onAction(CreditHistoryUiAction.MessageShown) },
    )
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PokeTopAppBar(
                title = stringResource(R.string.credit_history_title),
                onBack = { onAction(CreditHistoryUiAction.Back) },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.widthIn(max = PokeSizes.maxContentWidth).fillMaxSize()) {
                when (val content = state.content) {
                    CreditHistoryContent.Loading -> LoadingState()
                    is CreditHistoryContent.Error ->
                        ErrorState(error = content.error, onRetry = { onAction(CreditHistoryUiAction.Retry) })
                    else -> HistoryList(content, state.isRefreshing, onAction)
                }
            }
        }
    }
}
