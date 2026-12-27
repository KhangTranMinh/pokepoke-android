package com.khangtm.pokepoke.feature.shop.impl.presentation.transactions.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.shop.impl.presentation.components.SimulatedNotice
import com.khangtm.pokepoke.feature.shop.impl.presentation.transactions.TransactionsContent
import com.khangtm.pokepoke.feature.shop.impl.presentation.transactions.TransactionsUiAction
import com.khangtm.pokepoke.ui.common.EmptyState
import com.khangtm.pokepoke.ui.common.LoadMoreFooter
import com.khangtm.pokepoke.ui.common.LoadMoreState
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.translation.R

/** The list asks for the next page when the last visible row is within this many rows of the end. */
private const val PREFETCH_DISTANCE = 5

/** The lines, or the empty state; both can be pulled to read the history again. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TransactionList(
    content: TransactionsContent,
    isRefreshing: Boolean,
    onAction: (TransactionsUiAction) -> Unit,
) {
    val listState = rememberLazyListState()
    val items = content as? TransactionsContent.Items
    if (items != null) {
        ReachEndEffect(listState, items.transactions.size, items.loadMore) { onAction(TransactionsUiAction.ReachEnd) }
    }
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { onAction(TransactionsUiAction.Refresh) },
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = PokeSpacing.md),
        ) {
            item(key = "simulated") { SimulatedNotice() }
            if (items == null) {
                item(key = "empty") {
                    EmptyState(
                        title = stringResource(R.string.shop_transactions_empty),
                        modifier = Modifier.fillParentMaxSize(),
                        icon = PokeIcons.Credit,
                    )
                }
            } else {
                items(items.transactions, key = { it.id }) { TransactionRow(it) }
                item(key = "footer") {
                    LoadMoreFooter(items.loadMore, onRetry = { onAction(TransactionsUiAction.RetryLoadMore) })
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
