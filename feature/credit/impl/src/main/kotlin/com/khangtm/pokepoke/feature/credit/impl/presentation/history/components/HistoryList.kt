package com.khangtm.pokepoke.feature.credit.impl.presentation.history.components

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
import com.khangtm.pokepoke.feature.credit.impl.presentation.history.CreditHistoryContent
import com.khangtm.pokepoke.feature.credit.impl.presentation.history.CreditHistoryUiAction
import com.khangtm.pokepoke.ui.designsystem.component.state.EmptyState
import com.khangtm.pokepoke.ui.designsystem.component.state.LoadMoreFooter
import com.khangtm.pokepoke.ui.designsystem.icon.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.theme.PokeSpacing
import com.khangtm.pokepoke.ui.designsystem.theme.creditGold
import com.khangtm.pokepoke.ui.state.LoadMoreState
import com.khangtm.pokepoke.ui.translation.R

/** The list asks for the next page when the last visible row is within this many rows of the end. */
private const val PREFETCH_DISTANCE = 5

/** The entries, or the empty state; both can be pulled to read the history again. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HistoryList(content: CreditHistoryContent, isRefreshing: Boolean, onAction: (CreditHistoryUiAction) -> Unit) {
    val listState = rememberLazyListState()
    val items = content as? CreditHistoryContent.Items
    if (items != null) {
        ReachEndEffect(listState, items.entries.size, items.loadMore) { onAction(CreditHistoryUiAction.ReachEnd) }
    }
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { onAction(CreditHistoryUiAction.Refresh) },
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = PokeSpacing.sm),
        ) {
            if (items == null) {
                item(key = "empty") {
                    EmptyState(
                        title = stringResource(R.string.credit_empty),
                        modifier = Modifier.fillParentMaxSize(),
                        icon = PokeIcons.Credit,
                        iconTint = creditGold,
                    )
                }
            } else {
                items(items.entries, key = { it.id }) { EntryRow(it) }
                item(key = "footer") {
                    LoadMoreFooter(items.loadMore, onRetry = { onAction(CreditHistoryUiAction.RetryLoadMore) })
                }
            }
        }
    }
}

/** Keyed on [loadMore] too: a page of entries already shown adds no row, and the next one is still wanted. */
@Composable
private fun ReachEndEffect(listState: LazyListState, entryCount: Int, loadMore: LoadMoreState, onReachEnd: () -> Unit) {
    val nearEnd by remember(listState, entryCount) {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            last >= entryCount - PREFETCH_DISTANCE
        }
    }
    LaunchedEffect(nearEnd, entryCount, loadMore) { if (nearEnd && loadMore == LoadMoreState.Idle) onReachEnd() }
}
