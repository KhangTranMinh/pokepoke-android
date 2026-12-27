package com.khangtm.pokepoke.feature.credit.impl.presentation.history

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditEntry
import com.khangtm.pokepoke.ui.common.LoadMoreState
import com.khangtm.pokepoke.ui.common.UiMessage

internal sealed interface CreditHistoryContent {
    data object Loading : CreditHistoryContent
    data class Error(val error: AppError) : CreditHistoryContent
    data object Empty : CreditHistoryContent
    data class Items(val entries: List<CreditEntry>, val loadMore: LoadMoreState) : CreditHistoryContent
}

internal data class CreditHistoryUiState(
    val content: CreditHistoryContent = CreditHistoryContent.Loading,
    val isRefreshing: Boolean = false,
    /** A refresh that failed while something was already shown. */
    val message: UiMessage? = null,
)
