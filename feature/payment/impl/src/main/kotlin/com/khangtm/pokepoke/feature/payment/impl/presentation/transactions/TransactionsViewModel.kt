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
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.GetTransactionsUseCase
import com.khangtm.pokepoke.ui.common.LoadMoreState
import com.khangtm.pokepoke.ui.common.toUiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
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
    private var owner: String? = null

    /** Cursor of the page after the ones shown, exactly as the server gave it. */
    private var nextCursor: String? = null

    private var firstPageJob: Job? = null
    private var nextPageJob: Job? = null

    init {
        viewModelScope.launch {
            observeAuthState.awaitOwnerGone()
            stopLoading()
            _uiState.value = TransactionsUiState()
            navigator.execute(NavRequest.ResetTo(listOf(ProfileNavKey)))
        }
        viewModelScope.launch {
            owner = observeAuthState.currentUserId()
            loadFirstPage()
        }
    }

    fun onAction(action: TransactionsUiAction) {
        when (action) {
            TransactionsUiAction.Back -> navigator.goBack()
            TransactionsUiAction.Retry -> if (_uiState.value.content is TransactionsContent.Error) {
                _uiState.update { it.copy(content = TransactionsContent.Loading) }
                loadFirstPage()
            }
            TransactionsUiAction.Refresh -> refresh()
            TransactionsUiAction.ReachEnd -> loadMore(retry = false)
            TransactionsUiAction.RetryLoadMore -> loadMore(retry = true)
            TransactionsUiAction.MessageShown -> _uiState.update { it.copy(message = null) }
        }
    }

    private fun stopLoading() {
        firstPageJob?.cancel()
        nextPageJob?.cancel()
    }

    private fun refresh() {
        val state = _uiState.value
        val isShown = state.content is TransactionsContent.Items || state.content == TransactionsContent.Empty
        if (!isShown || state.isRefreshing) return
        // The list is about to be replaced: a page on its way would be added to the wrong one.
        nextPageJob?.cancel()
        val items = state.content as? TransactionsContent.Items
        val content = items?.takeIf { it.loadMore == LoadMoreState.Loading }?.copy(loadMore = LoadMoreState.Idle)
        _uiState.update { it.copy(content = content ?: it.content, isRefreshing = true) }
        loadFirstPage()
    }

    private fun loadFirstPage() {
        firstPageJob?.cancel()
        firstPageJob = viewModelScope.launch {
            val result = getTransactions(null)
            if (observeAuthState.currentUserId() != owner) return@launch
            when (result) {
                is AppResult.Success ->
                    _uiState.update { it.copy(content = firstPage(result.value), isRefreshing = false) }
                is AppResult.Failure -> _uiState.update {
                    if (it.isRefreshing) {
                        it.copy(isRefreshing = false, message = result.error.toUiMessage())
                    } else {
                        it.copy(content = TransactionsContent.Error(result.error))
                    }
                }
            }
        }
    }

    private fun firstPage(page: TransactionPage): TransactionsContent {
        nextCursor = page.nextCursor
        val items = page.items.distinctBy { it.id }
        return if (items.isEmpty()) TransactionsContent.Empty else TransactionsContent.Items(items, footer(page))
    }

    private fun footer(page: TransactionPage): LoadMoreState =
        if (page.nextCursor == null) LoadMoreState.EndReached else LoadMoreState.Idle

    /** One page at a time; after an error only [retry] asks again. */
    private fun loadMore(retry: Boolean) {
        val state = _uiState.value
        val items = state.content as? TransactionsContent.Items ?: return
        val allowed = if (retry) items.loadMore is LoadMoreState.Error else items.loadMore == LoadMoreState.Idle
        if (!allowed || state.isRefreshing) return
        show(items.copy(loadMore = LoadMoreState.Loading))
        nextPageJob = viewModelScope.launch {
            val result = getTransactions(nextCursor)
            if (observeAuthState.currentUserId() != owner) return@launch
            when (result) {
                is AppResult.Success -> {
                    nextCursor = result.value.nextCursor
                    val all = (items.transactions + result.value.items).distinctBy { it.id }
                    show(TransactionsContent.Items(all, footer(result.value)))
                }
                is AppResult.Failure -> show(items.copy(loadMore = LoadMoreState.Error(result.error)))
            }
        }
    }

    private fun show(content: TransactionsContent) = _uiState.update { it.copy(content = content) }
}
