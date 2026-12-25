package com.khangtm.pokepoke.feature.credit.impl.presentation.history

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.credit.impl.presentation.history.components.Balance
import com.khangtm.pokepoke.feature.credit.impl.presentation.history.components.History
import com.khangtm.pokepoke.ui.designsystem.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.PokeTopAppBar
import com.khangtm.pokepoke.ui.translation.R

@Composable
internal fun CreditHistoryScreen(
    state: CreditHistoryUiState,
    onAction: (CreditHistoryUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PokeTopAppBar(
                title = stringResource(R.string.credit_history_title),
                onBack = { onAction(CreditHistoryUiAction.Back) },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = PokeSizes.maxContentWidth).fillMaxSize()) {
                state.balance?.let { Balance(it) }
                Box(Modifier.weight(1f).fillMaxWidth()) { History(state.content, onAction) }
            }
        }
    }
}
