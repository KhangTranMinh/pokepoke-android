package com.khangtm.pokepoke.feature.credit.impl.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditPage
import com.khangtm.pokepoke.feature.credit.impl.domain.usecase.GetCreditEntriesUseCase
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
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
internal class CreditHistoryViewModel @Inject constructor(
    private val getCreditEntries: GetCreditEntriesUseCase,
    observeAuthState: ObserveAuthStateUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreditHistoryUiState())
    val uiState: StateFlow<CreditHistoryUiState> = _uiState.asStateFlow()

    /** Cursor of the page after the ones shown, exactly as the server gave it. */
    private var nextCursor: String? = null

    private var firstPageLoad: Job? = null
    private var nextPageLoad: Job? = null

    init {
        // The backend answering 401 signs this device out locally: nothing here can work any more.
        viewModelScope.launch {
            observeAuthState().collect { result ->
                val auth = (result as? AppResult.Success)?.value
                if (auth == AuthState.LoggedOut || result is AppResult.Failure) {
                    navigator.execute(NavRequest.ResetTo(listOf(ProfileNavKey)))
                }
            }
        }
        loadFirstPage()
    }

    fun onAction(action: CreditHistoryUiAction) {
        when (action) {
            CreditHistoryUiAction.Back -> navigator.goBack()
            CreditHistoryUiAction.Retry -> if (_uiState.value.content is CreditHistoryContent.Error) {
                show(CreditHistoryContent.Loading)
                loadFirstPage()
            }
            CreditHistoryUiAction.Refresh -> refresh()
            CreditHistoryUiAction.ReachEnd -> loadMore(retry = false)
            CreditHistoryUiAction.RetryLoadMore -> loadMore(retry = true)
            CreditHistoryUiAction.MessageShown -> _uiState.update { it.copy(message = null) }
        }
    }

    private fun refresh() {
        val state = _uiState.value
        val isShown = state.content is CreditHistoryContent.Items || state.content == CreditHistoryContent.Empty
        if (!isShown || state.isRefreshing) return
        // The list is about to be replaced: a page on its way would be added to the wrong one.
        nextPageLoad?.cancel()
        val items = state.content as? CreditHistoryContent.Items
        val content = items?.takeIf { it.loadMore == LoadMoreState.Loading }?.copy(loadMore = LoadMoreState.Idle)
        _uiState.update { it.copy(content = content ?: it.content, isRefreshing = true) }
        loadFirstPage()
    }

    private fun loadFirstPage() {
        firstPageLoad?.cancel()
        firstPageLoad = viewModelScope.launch {
            when (val result = getCreditEntries(null)) {
                is AppResult.Success ->
                    _uiState.update { it.copy(content = firstPage(result.value), isRefreshing = false) }
                is AppResult.Failure -> _uiState.update {
                    if (it.isRefreshing) {
                        it.copy(isRefreshing = false, message = result.error.toUiMessage())
                    } else {
                        it.copy(content = CreditHistoryContent.Error(result.error))
                    }
                }
            }
        }
    }

    private fun firstPage(page: CreditPage): CreditHistoryContent {
        nextCursor = page.nextCursor
        val entries = page.entries.distinctBy { it.id }
        return if (entries.isEmpty()) CreditHistoryContent.Empty else CreditHistoryContent.Items(entries, footer(page))
    }

    private fun footer(page: CreditPage): LoadMoreState =
        if (page.nextCursor == null) LoadMoreState.EndReached else LoadMoreState.Idle

    /** One page at a time; after an error only [retry] asks again. */
    private fun loadMore(retry: Boolean) {
        val state = _uiState.value
        val items = state.content as? CreditHistoryContent.Items ?: return
        val allowed = if (retry) items.loadMore is LoadMoreState.Error else items.loadMore == LoadMoreState.Idle
        if (!allowed || state.isRefreshing) return
        show(items.copy(loadMore = LoadMoreState.Loading))
        nextPageLoad = viewModelScope.launch {
            when (val result = getCreditEntries(nextCursor)) {
                is AppResult.Success -> {
                    nextCursor = result.value.nextCursor
                    val entries = (items.entries + result.value.entries).distinctBy { it.id }
                    show(CreditHistoryContent.Items(entries, footer(result.value)))
                }
                is AppResult.Failure -> show(items.copy(loadMore = LoadMoreState.Error(result.error)))
            }
        }
    }

    private fun show(content: CreditHistoryContent) = _uiState.update { it.copy(content = content) }
}
