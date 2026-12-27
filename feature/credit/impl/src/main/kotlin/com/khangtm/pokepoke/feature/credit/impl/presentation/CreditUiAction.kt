package com.khangtm.pokepoke.feature.credit.impl.presentation

internal sealed interface CreditUiAction {
    data object Back : CreditUiAction

    /** Loads the balance and the first page again. */
    data object Retry : CreditUiAction
    data object ReachEnd : CreditUiAction
    data object RetryLoadMore : CreditUiAction
}
