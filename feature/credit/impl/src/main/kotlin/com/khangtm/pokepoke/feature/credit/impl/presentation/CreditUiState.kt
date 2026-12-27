package com.khangtm.pokepoke.feature.credit.impl.presentation

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditEntry
import com.khangtm.pokepoke.ui.common.LoadMoreState

internal sealed interface CreditHistoryContent {
    data object Loading : CreditHistoryContent
    data class Error(val error: AppError) : CreditHistoryContent
    data object Empty : CreditHistoryContent
    data class Items(val entries: List<CreditEntry>, val loadMore: LoadMoreState) : CreditHistoryContent
}

internal data class CreditUiState(
    /** `null` until a balance of this user is saved, and while the `credit_balance` flag is off. */
    val balance: CreditBalance? = null,
    /** `null` = no history part: the `credit_balance` flag is off. */
    val history: CreditHistoryContent? = null,
)
