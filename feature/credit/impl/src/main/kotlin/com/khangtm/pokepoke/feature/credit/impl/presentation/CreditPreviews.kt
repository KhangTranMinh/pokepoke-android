package com.khangtm.pokepoke.feature.credit.impl.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditEntry
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditReason
import com.khangtm.pokepoke.ui.common.LoadMoreState
import com.khangtm.pokepoke.ui.designsystem.PokeTheme

/** Sample states shared by the previews and the screenshot tests. */
internal object CreditSamples {
    /** 2026-01-02 03:04 UTC. */
    private const val BASE = 1_767_323_040_000L

    val entries = listOf(
        CreditEntry(42, 50, 69, CreditReason.ADMIN_ADJUST, BASE),
        CreditEntry(30, -1, 19, CreditReason.CHAT_QUESTION, BASE - 3_600_000L),
        CreditEntry(17, 20, 20, CreditReason.WELCOME, BASE - 86_400_000L),
    )

    val loading = CreditUiState(history = CreditHistoryContent.Loading)
    val items = CreditUiState(
        balance = CreditBalance(69, isStale = false),
        history = CreditHistoryContent.Items(entries, LoadMoreState.EndReached),
    )
    val stale = items.copy(balance = CreditBalance(69, isStale = true))
    val loadingMore = items.copy(history = CreditHistoryContent.Items(entries, LoadMoreState.Loading))
    val loadMoreError = items.copy(
        history = CreditHistoryContent.Items(entries, LoadMoreState.Error(AppError.NoConnection)),
    )
    val empty = CreditUiState(CreditBalance(0, isStale = false), CreditHistoryContent.Empty)
    /** `credit_balance` off: only the top-up part is on the page. */
    val balanceOff = CreditUiState()
    val error = CreditUiState(CreditBalance(69, isStale = true), CreditHistoryContent.Error(AppError.NoConnection))
}

internal class CreditStateProvider : PreviewParameterProvider<CreditUiState> {
    override val values = sequenceOf(
        CreditSamples.loading,
        CreditSamples.items,
        CreditSamples.stale,
        CreditSamples.loadingMore,
        CreditSamples.loadMoreError,
        CreditSamples.empty,
        CreditSamples.error,
    )
}

@PreviewLightDark
@Composable
private fun CreditScreenPreview(
    @PreviewParameter(CreditStateProvider::class) state: CreditUiState,
) {
    PokeTheme { CreditScreen(state = state, onAction = {}) }
}
