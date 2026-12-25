package com.khangtm.pokepoke.feature.credit.impl.presentation.history

internal sealed interface CreditHistoryUiAction {
    data object Back : CreditHistoryUiAction

    /** Loads the balance and the first page again. */
    data object Retry : CreditHistoryUiAction
    data object ReachEnd : CreditHistoryUiAction
    data object RetryLoadMore : CreditHistoryUiAction
}
