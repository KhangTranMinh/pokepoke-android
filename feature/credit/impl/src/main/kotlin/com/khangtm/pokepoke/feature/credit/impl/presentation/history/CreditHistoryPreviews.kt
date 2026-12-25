package com.khangtm.pokepoke.feature.credit.impl.presentation.history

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
internal object CreditHistorySamples {
    /** 2026-01-02 03:04 UTC. */
    private const val BASE = 1_767_323_040_000L

    val entries = listOf(
        CreditEntry(42, 50, 69, CreditReason.ADMIN_ADJUST, BASE),
        CreditEntry(30, -1, 19, CreditReason.CHAT_QUESTION, BASE - 3_600_000L),
        CreditEntry(17, 20, 20, CreditReason.WELCOME, BASE - 86_400_000L),
    )

    val loading = CreditHistoryUiState()
    val items = CreditHistoryUiState(
        balance = CreditBalance(69, isStale = false),
        content = CreditHistoryContent.Items(entries, LoadMoreState.EndReached),
    )
    val stale = items.copy(balance = CreditBalance(69, isStale = true))
    val loadingMore = items.copy(content = CreditHistoryContent.Items(entries, LoadMoreState.Loading))
    val loadMoreError = items.copy(
        content = CreditHistoryContent.Items(entries, LoadMoreState.Error(AppError.NoConnection)),
    )
    val empty = CreditHistoryUiState(CreditBalance(0, isStale = false), CreditHistoryContent.Empty)
    val error = CreditHistoryUiState(CreditBalance(69, isStale = true), CreditHistoryContent.Error(AppError.NoConnection))
}

internal class CreditHistoryStateProvider : PreviewParameterProvider<CreditHistoryUiState> {
    override val values = sequenceOf(
        CreditHistorySamples.loading,
        CreditHistorySamples.items,
        CreditHistorySamples.stale,
        CreditHistorySamples.loadingMore,
        CreditHistorySamples.loadMoreError,
        CreditHistorySamples.empty,
        CreditHistorySamples.error,
    )
}

@PreviewLightDark
@Composable
private fun CreditHistoryScreenPreview(
    @PreviewParameter(CreditHistoryStateProvider::class) state: CreditHistoryUiState,
) {
    PokeTheme { CreditHistoryScreen(state = state, onAction = {}) }
}
