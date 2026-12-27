package com.khangtm.pokepoke.feature.shop.impl.presentation.transactions

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.shop.impl.domain.model.ShopTransaction
import com.khangtm.pokepoke.ui.common.LoadMoreState
import com.khangtm.pokepoke.ui.common.UiMessage

internal sealed interface TransactionsContent {
    data object Loading : TransactionsContent
    data class Error(val error: AppError) : TransactionsContent
    data object Empty : TransactionsContent
    data class Items(val transactions: List<ShopTransaction>, val loadMore: LoadMoreState) : TransactionsContent
}

internal data class TransactionsUiState(
    val content: TransactionsContent = TransactionsContent.Loading,
    val isRefreshing: Boolean = false,
    /** A refresh that failed while something was already shown. */
    val message: UiMessage? = null,
)
