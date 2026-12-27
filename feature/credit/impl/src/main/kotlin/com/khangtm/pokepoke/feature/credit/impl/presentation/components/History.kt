package com.khangtm.pokepoke.feature.credit.impl.presentation.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.credit.impl.presentation.CreditHistoryContent
import com.khangtm.pokepoke.feature.credit.impl.presentation.CreditHistoryUiAction
import com.khangtm.pokepoke.ui.common.EmptyState
import com.khangtm.pokepoke.ui.common.ErrorState
import com.khangtm.pokepoke.ui.common.LoadMoreFooter
import com.khangtm.pokepoke.ui.common.LoadingState
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.creditGold
import com.khangtm.pokepoke.ui.translation.R

/** The list asks for the next page when the last visible row is within this many rows of the end. */
private const val PREFETCH_DISTANCE = 5

@Composable
internal fun History(content: CreditHistoryContent, onAction: (CreditHistoryUiAction) -> Unit) {
    when (content) {
        CreditHistoryContent.Loading -> LoadingState()
        is CreditHistoryContent.Error ->
            ErrorState(error = content.error, onRetry = { onAction(CreditHistoryUiAction.Retry) })
        CreditHistoryContent.Empty -> EmptyState(title = stringResource(R.string.credit_empty), icon = PokeIcons.Credit, iconTint = creditGold)
        is CreditHistoryContent.Items -> {
            val listState = rememberLazyListState()
            ReachEndEffect(listState, content.entries.size) { onAction(CreditHistoryUiAction.ReachEnd) }
            LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                items(content.entries, key = { it.id }) { EntryRow(it) }
                item(key = "footer") {
                    LoadMoreFooter(content.loadMore, onRetry = { onAction(CreditHistoryUiAction.RetryLoadMore) })
                }
            }
        }
    }
}

@Composable
private fun ReachEndEffect(listState: LazyListState, itemCount: Int, onReachEnd: () -> Unit) {
    val nearEnd by remember(listState, itemCount) {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            itemCount > 0 && last >= itemCount - PREFETCH_DISTANCE
        }
    }
    LaunchedEffect(nearEnd, itemCount) { if (nearEnd) onReachEnd() }
}
