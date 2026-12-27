package com.khangtm.pokepoke.feature.credit.impl.presentation.history

internal sealed interface CreditHistoryUiAction {
    data object Back : CreditHistoryUiAction

    /** After the first page failed. */
    data object Retry : CreditHistoryUiAction
    data object Refresh : CreditHistoryUiAction
    data object ReachEnd : CreditHistoryUiAction
    data object RetryLoadMore : CreditHistoryUiAction
    data object MessageShown : CreditHistoryUiAction
}
