package com.khangtm.pokepoke.feature.payment.impl.presentation.transactions

import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionType

internal sealed interface TransactionsUiAction {
    data object Back : TransactionsUiAction
    data class Select(val type: TransactionType) : TransactionsUiAction

    /** After the first page failed. */
    data class Retry(val type: TransactionType) : TransactionsUiAction
    data class Refresh(val type: TransactionType) : TransactionsUiAction
    data class ReachEnd(val type: TransactionType) : TransactionsUiAction
    data class RetryLoadMore(val type: TransactionType) : TransactionsUiAction
    data object MessageShown : TransactionsUiAction
}
