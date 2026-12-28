package com.khangtm.pokepoke.feature.payment.impl.presentation.transactions.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionType
import com.khangtm.pokepoke.feature.payment.impl.presentation.transactions.TransactionsContent
import com.khangtm.pokepoke.feature.payment.impl.presentation.transactions.TransactionsUiAction
import com.khangtm.pokepoke.ui.designsystem.component.state.EmptyState
import com.khangtm.pokepoke.ui.designsystem.component.state.LoadMoreFooter
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.state.LoadMoreState
import com.khangtm.pokepoke.ui.translation.R

/** The list asks for the next page when the last visible row is within this many rows of the end. */
private const val PREFETCH_DISTANCE = 5

/** The lines, or the empty state; both can be pulled to read the history again. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TransactionList(
    type: TransactionType,
    content: TransactionsContent,
    isRefreshing: Boolean,
    listState: LazyListState,
    onAction: (TransactionsUiAction) -> Unit,
) {
    val items = content as? TransactionsContent.Items
    if (items != null) {
        ReachEndEffect(listState, items.transactions.size, items.loadMore) { onAction(TransactionsUiAction.ReachEnd(type)) }
    }
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { onAction(TransactionsUiAction.Refresh(type)) },
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = PokeSpacing.md),
        ) {
            if (items == null) {
                item(key = "empty") {
                    EmptyState(
                        title = stringResource(R.string.payment_transactions_empty),
                        modifier = Modifier.fillParentMaxSize(),
                        icon = PokeIcons.Transactions,
                    )
                }
            } else {
                items(items.transactions, key = { it.id }) { TransactionRow(it) }
                item(key = "footer") {
                    LoadMoreFooter(items.loadMore, onRetry = { onAction(TransactionsUiAction.RetryLoadMore(type)) })
                }
            }
        }
    }
}

/** Keyed on [loadMore] too: a page of lines already shown adds no row, and the next one is still wanted. */
@Composable
private fun ReachEndEffect(listState: LazyListState, itemCount: Int, loadMore: LoadMoreState, onReachEnd: () -> Unit) {
    val nearEnd by remember(listState, itemCount) {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            last >= itemCount - PREFETCH_DISTANCE
        }
    }
    LaunchedEffect(nearEnd, itemCount, loadMore) { if (nearEnd && loadMore == LoadMoreState.Idle) onReachEnd() }
}
