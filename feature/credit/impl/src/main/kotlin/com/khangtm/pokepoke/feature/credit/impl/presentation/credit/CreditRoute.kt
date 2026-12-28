package com.khangtm.pokepoke.feature.credit.impl.presentation.credit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khangtm.pokepoke.feature.credit.api.CreditTopUp

@Composable
internal fun CreditRoute(
    topUp: CreditTopUp,
    modifier: Modifier = Modifier,
    viewModel: CreditViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CreditScreen(
        state = state,
        onAction = viewModel::onAction,
        modifier = modifier,
        topUp = topUp.content(),
    )
}
