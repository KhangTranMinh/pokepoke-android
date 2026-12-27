package com.khangtm.pokepoke.feature.payment.impl.presentation.transactions

internal sealed interface TransactionsUiAction {
    data object Back : TransactionsUiAction

    /** After the first page failed. */
    data object Retry : TransactionsUiAction
    data object Refresh : TransactionsUiAction
    data object ReachEnd : TransactionsUiAction
    data object RetryLoadMore : TransactionsUiAction
    data object MessageShown : TransactionsUiAction
}
