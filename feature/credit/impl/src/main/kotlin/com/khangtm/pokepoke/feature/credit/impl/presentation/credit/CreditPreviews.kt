package com.khangtm.pokepoke.feature.credit.impl.presentation.credit

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.ui.designsystem.theme.PokeTheme

/** Sample states shared by the previews and the screenshot tests. */
internal object CreditSamples {
    /** No balance saved yet. */
    val noBalance = CreditUiState(showsHistory = true)
    val balance = CreditUiState(CreditBalance(69, isStale = false), showsHistory = true)
    val stale = balance.copy(balance = CreditBalance(69, isStale = true))

    /** `credit_balance` off: only the top-up part is on the page. */
    val balanceOff = CreditUiState()
}

internal class CreditStateProvider : PreviewParameterProvider<CreditUiState> {
    override val values = sequenceOf(CreditSamples.noBalance, CreditSamples.balance, CreditSamples.stale)
}

@PreviewLightDark
@Composable
private fun CreditScreenPreview(
    @PreviewParameter(CreditStateProvider::class) state: CreditUiState,
) {
    PokeTheme { CreditScreen(state = state, onAction = {}) }
}
