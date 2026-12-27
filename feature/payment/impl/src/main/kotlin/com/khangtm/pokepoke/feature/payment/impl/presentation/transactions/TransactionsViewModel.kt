package com.khangtm.pokepoke.feature.payment.impl.presentation.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.payment.impl.domain.awaitOwnerGone
import com.khangtm.pokepoke.feature.payment.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionPage
import com.khangtm.pokepoke.feature.payment.impl.domain.model.TransactionType
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.GetTransactionsUseCase
import com.khangtm.pokepoke.ui.common.LoadMoreState
import com.khangtm.pokepoke.ui.common.toUiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class TransactionsViewModel @Inject constructor(
    private val getTransactions: GetTransactionsUseCase,
    private val observeAuthState: ObserveAuthStateUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionsUiState())
    val uiState: StateFlow<TransactionsUiState> = _uiState.asStateFlow()

    /** Whose history this screen shows: an answer that arrives for anybody else is dropped. */
    private val owner = viewModelScope.async { observeAuthState.currentUserId() }

    /** What one tab is loading. */
    private class Pages {
        var isStarted = false

        /** Cursor of the page after the ones shown, exactly as the server gave it. */
        var nextCursor: String? = null
        var firstPageJob: Job? = null
        var nextPageJob: Job? = null
    }

    private val pages = TransactionType.entries.associateWith { Pages() }

    init {
        viewModelScope.launch {
            observeAuthState.awaitOwnerGone()
            stopLoading()
            _uiState.value = TransactionsUiState()
            navigator.execute(NavRequest.ResetTo(listOf(ProfileNavKey)))
        }
        start(TransactionType.TOPUP)
    }

    fun onAction(action: TransactionsUiAction) {
        when (action) {
            TransactionsUiAction.Back -> navigator.goBack()
            is TransactionsUiAction.Select -> {
                _uiState.update { it.copy(selected = action.type) }
                start(action.type)
            }
            is TransactionsUiAction.Retry -> if (tab(action.type).content is TransactionsContent.Error) {
                update(action.type) { it.copy(content = TransactionsContent.Loading) }
                loadFirstPage(action.type)
            }
            is TransactionsUiAction.Refresh -> refresh(action.type)
            is TransactionsUiAction.ReachEnd -> loadMore(action.type, retry = false)
            is TransactionsUiAction.RetryLoadMore -> loadMore(action.type, retry = true)
            TransactionsUiAction.MessageShown -> _uiState.update { it.copy(message = null) }
        }
    }

    /** A tab loads when it is first shown. */
    private fun start(type: TransactionType) {
        val tabPages = pages.getValue(type)
        if (tabPages.isStarted) return
        tabPages.isStarted = true
        loadFirstPage(type)
    }

    private fun stopLoading() = pages.values.forEach {
        it.firstPageJob?.cancel()
        it.nextPageJob?.cancel()
    }

    private fun refresh(type: TransactionType) {
        val state = tab(type)
        val isShown = state.content is TransactionsContent.Items || state.content == TransactionsContent.Empty
        if (!isShown || state.isRefreshing) return
        // The list is about to be replaced: a page on its way would be added to the wrong one.
        pages.getValue(type).nextPageJob?.cancel()
        val items = state.content as? TransactionsContent.Items
        val content = items?.takeIf { it.loadMore == LoadMoreState.Loading }?.copy(loadMore = LoadMoreState.Idle)
        update(type) { it.copy(content = content ?: it.content, isRefreshing = true) }
        loadFirstPage(type)
    }

    private fun loadFirstPage(type: TransactionType) {
        val tabPages = pages.getValue(type)
        tabPages.firstPageJob?.cancel()
        tabPages.firstPageJob = viewModelScope.launch {
            val userId = owner.await()
            val result = getTransactions(type, null)
            if (observeAuthState.currentUserId() != userId) return@launch
            when (result) {
                is AppResult.Success -> update(type) { TransactionsTab(firstPage(type, result.value)) }
                is AppResult.Failure -> if (tab(type).isRefreshing) {
                    update(type) { it.copy(isRefreshing = false) }
                    _uiState.update { it.copy(message = result.error.toUiMessage()) }
                } else {
                    update(type) { it.copy(content = TransactionsContent.Error(result.error)) }
                }
            }
        }
    }

    private fun firstPage(type: TransactionType, page: TransactionPage): TransactionsContent {
        pages.getValue(type).nextCursor = page.nextCursor
        val items = page.items.distinctBy { it.id }
        return if (items.isEmpty()) TransactionsContent.Empty else TransactionsContent.Items(items, footer(page))
    }

    private fun footer(page: TransactionPage): LoadMoreState =
        if (page.nextCursor == null) LoadMoreState.EndReached else LoadMoreState.Idle

    /** One page at a time; after an error only [retry] asks again. */
    private fun loadMore(type: TransactionType, retry: Boolean) {
        val state = tab(type)
        val items = state.content as? TransactionsContent.Items ?: return
        val allowed = if (retry) items.loadMore is LoadMoreState.Error else items.loadMore == LoadMoreState.Idle
        if (!allowed || state.isRefreshing) return
        show(type, items.copy(loadMore = LoadMoreState.Loading))
        val tabPages = pages.getValue(type)
        tabPages.nextPageJob = viewModelScope.launch {
            val userId = owner.await()
            val result = getTransactions(type, tabPages.nextCursor)
            if (observeAuthState.currentUserId() != userId) return@launch
            when (result) {
                is AppResult.Success -> {
                    tabPages.nextCursor = result.value.nextCursor
                    val all = (items.transactions + result.value.items).distinctBy { it.id }
                    show(type, TransactionsContent.Items(all, footer(result.value)))
                }
                is AppResult.Failure -> show(type, items.copy(loadMore = LoadMoreState.Error(result.error)))
            }
        }
    }

    private fun tab(type: TransactionType) = _uiState.value.tab(type)

    private fun update(type: TransactionType, change: (TransactionsTab) -> TransactionsTab) =
        _uiState.update { it.withTab(type, change(it.tab(type))) }

    private fun show(type: TransactionType, content: TransactionsContent) = update(type) { it.copy(content = content) }
}
