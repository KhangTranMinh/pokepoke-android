package com.khangtm.pokepoke.feature.payment.impl.presentation.transactions

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentTransaction
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionType
import com.khangtm.pokepoke.ui.common.LoadMoreState
import com.khangtm.pokepoke.ui.common.UiMessage

internal sealed interface TransactionsContent {
    data object Loading : TransactionsContent
    data class Error(val error: AppError) : TransactionsContent
    data object Empty : TransactionsContent
    data class Items(val transactions: List<PaymentTransaction>, val loadMore: LoadMoreState) : TransactionsContent
}

/** One tab: its own list, loading, error and refresh. */
internal data class TransactionsTab(
    val content: TransactionsContent = TransactionsContent.Loading,
    val isRefreshing: Boolean = false,
)

internal data class TransactionsUiState(
    val selected: TransactionType = TransactionType.TOPUP,
    val topUps: TransactionsTab = TransactionsTab(),
    val plans: TransactionsTab = TransactionsTab(),
    /** A refresh that failed while something was already shown. */
    val message: UiMessage? = null,
) {
    fun tab(type: TransactionType): TransactionsTab = when (type) {
        TransactionType.TOPUP -> topUps
        TransactionType.SUBSCRIPTION -> plans
    }

    fun withTab(type: TransactionType, tab: TransactionsTab): TransactionsUiState = when (type) {
        TransactionType.TOPUP -> copy(topUps = tab)
        TransactionType.SUBSCRIPTION -> copy(plans = tab)
    }
}
