package com.khangtm.pokepoke.feature.credit.impl.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.khangtm.pokepoke.feature.credit.impl.presentation.CreditHistoryContent
import com.khangtm.pokepoke.feature.credit.impl.presentation.CreditUiAction
import com.khangtm.pokepoke.ui.common.EmptyState
import com.khangtm.pokepoke.ui.common.ErrorState
import com.khangtm.pokepoke.ui.common.LoadMoreFooter
import com.khangtm.pokepoke.ui.common.LoadingState
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.PokeSectionHeader
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.designsystem.creditGold
import com.khangtm.pokepoke.ui.translation.R

/** The list asks for the next page when the last visible row is within this many rows of the end. */
private const val PREFETCH_DISTANCE = 5

/** The history part of the page: its header, then the entries or what stands in for them. */
internal fun LazyListScope.historyItems(content: CreditHistoryContent, onAction: (CreditUiAction) -> Unit) {
    item(key = "history") {
        PokeSectionHeader(
            text = stringResource(R.string.credit_history_title),
            modifier = Modifier.padding(top = PokeSpacing.xl, bottom = PokeSpacing.xs),
        )
    }
    when (content) {
        CreditHistoryContent.Loading -> item(key = "history_loading") {
            LoadingState(Modifier.padding(PokeSpacing.xl))
        }
        is CreditHistoryContent.Error -> item(key = "history_error") {
            ErrorState(error = content.error, onRetry = { onAction(CreditUiAction.Retry) })
        }
        CreditHistoryContent.Empty -> item(key = "history_empty") {
            EmptyState(title = stringResource(R.string.credit_empty), icon = PokeIcons.Credit, iconTint = creditGold)
        }
        is CreditHistoryContent.Items -> {
            items(content.entries, key = { it.id }) { EntryRow(it) }
            item(key = "history_footer") {
                LoadMoreFooter(content.loadMore, onRetry = { onAction(CreditUiAction.RetryLoadMore) })
            }
        }
    }
}

@Composable
internal fun HistoryReachEndEffect(listState: LazyListState, entryCount: Int, onReachEnd: () -> Unit) {
    val nearEnd by remember(listState, entryCount) {
        derivedStateOf {
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            last >= 0 && last >= info.totalItemsCount - PREFETCH_DISTANCE
        }
    }
    LaunchedEffect(nearEnd, entryCount) { if (nearEnd) onReachEnd() }
}
