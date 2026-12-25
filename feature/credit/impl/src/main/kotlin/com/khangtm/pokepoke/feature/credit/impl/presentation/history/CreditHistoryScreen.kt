package com.khangtm.pokepoke.feature.credit.impl.presentation.history

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.core.os.ConfigurationCompat
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.feature.credit.impl.domain.CreditEntry
import com.khangtm.pokepoke.feature.credit.impl.domain.CreditReason
import com.khangtm.pokepoke.ui.common.EmptyState
import com.khangtm.pokepoke.ui.common.ErrorState
import com.khangtm.pokepoke.ui.common.LoadMoreFooter
import com.khangtm.pokepoke.ui.common.LoadingState
import com.khangtm.pokepoke.ui.designsystem.PokeIcons
import com.khangtm.pokepoke.ui.designsystem.PokeListItem
import com.khangtm.pokepoke.ui.designsystem.PokeSizes
import com.khangtm.pokepoke.ui.designsystem.PokeSpacing
import com.khangtm.pokepoke.ui.designsystem.PokeTopAppBar
import com.khangtm.pokepoke.ui.translation.R
import java.text.DateFormat
import java.util.Date

/** The list asks for the next page when the last visible row is within this many rows of the end. */
private const val PREFETCH_DISTANCE = 5

@Composable
internal fun CreditHistoryScreen(
    state: CreditHistoryUiState,
    onAction: (CreditHistoryUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PokeTopAppBar(
                title = stringResource(R.string.credit_history_title),
                onBack = { onAction(CreditHistoryUiAction.Back) },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = PokeSizes.maxContentWidth).fillMaxSize()) {
                state.balance?.let { Balance(it) }
                Box(Modifier.weight(1f).fillMaxWidth()) { History(state.content, onAction) }
            }
        }
    }
}

@Composable
private fun Balance(balance: CreditBalance, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.padding(PokeSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.credit_your_balance),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = balance.balance.toString(), style = MaterialTheme.typography.headlineMedium)
        if (balance.isStale) {
            Text(
                text = stringResource(R.string.credit_not_updated),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun History(content: CreditHistoryContent, onAction: (CreditHistoryUiAction) -> Unit) {
    when (content) {
        CreditHistoryContent.Loading -> LoadingState()
        is CreditHistoryContent.Error ->
            ErrorState(error = content.error, onRetry = { onAction(CreditHistoryUiAction.Retry) })
        CreditHistoryContent.Empty -> EmptyState(title = stringResource(R.string.credit_empty), icon = PokeIcons.Credit)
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

@Composable
private fun EntryRow(entry: CreditEntry) {
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0]
    val time = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale)
        .format(Date(entry.createdAtEpochMillis))
    PokeListItem(
        headline = stringResource(entry.reason.labelRes()),
        modifier = Modifier.semantics(mergeDescendants = true) {},
        supporting = time + "\n" + stringResource(R.string.credit_balance_after, entry.balanceAfter),
        trailing = {
            Text(
                text = if (entry.amount > 0) "+${entry.amount}" else entry.amount.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = if (entry.amount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            )
        },
    )
}

@StringRes
private fun CreditReason.labelRes(): Int = when (this) {
    CreditReason.WELCOME -> R.string.credit_reason_welcome
    CreditReason.ADMIN_ADJUST -> R.string.credit_reason_admin_adjust
    CreditReason.QUIZ_CORRECT -> R.string.credit_reason_quiz_correct
    CreditReason.QUIZ_RETRY_CORRECT -> R.string.credit_reason_quiz_retry_correct
    CreditReason.CHAT_QUESTION -> R.string.credit_reason_chat_question
    CreditReason.REWARD_REDEEM -> R.string.credit_reason_reward_redeem
    CreditReason.TOPUP -> R.string.credit_reason_topup
    CreditReason.REFUND -> R.string.credit_reason_refund
    CreditReason.OTHER -> R.string.credit_reason_other
}
