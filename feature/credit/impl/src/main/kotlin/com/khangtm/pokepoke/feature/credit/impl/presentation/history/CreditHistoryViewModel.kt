package com.khangtm.pokepoke.feature.credit.impl.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.credit.api.ObserveCreditBalanceUseCase
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.credit.impl.domain.model.CreditPage
import com.khangtm.pokepoke.feature.credit.impl.domain.usecase.GetCreditEntriesUseCase
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.ui.common.LoadMoreState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class CreditHistoryViewModel @Inject constructor(
    observeCreditBalance: ObserveCreditBalanceUseCase,
    private val refreshCredit: RefreshCreditUseCase,
    private val getCreditEntries: GetCreditEntriesUseCase,
    observeAuthState: ObserveAuthStateUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreditHistoryUiState())
    val uiState: StateFlow<CreditHistoryUiState> = _uiState.asStateFlow()

    /** Cursor of the page after the ones shown, exactly as the server gave it. */
    private var nextCursor: String? = null

    init {
        viewModelScope.launch {
            observeCreditBalance().collect { result ->
                if (result is AppResult.Success) _uiState.update { it.copy(balance = result.value) }
            }
        }
        // The backend answering 401 signs this device out locally: nothing here can work any more.
        viewModelScope.launch {
            observeAuthState().collect { result ->
                val auth = (result as? AppResult.Success)?.value
                if (auth == AuthState.LoggedOut || result is AppResult.Failure) {
                    navigator.execute(NavRequest.ResetTo(listOf(ProfileNavKey)))
                }
            }
        }
        load()
    }

    fun onAction(action: CreditHistoryUiAction) {
        when (action) {
            CreditHistoryUiAction.Back -> navigator.goBack()
            CreditHistoryUiAction.Retry -> if (_uiState.value.content is CreditHistoryContent.Error) {
                _uiState.update { it.copy(content = CreditHistoryContent.Loading) }
                load()
            }
            CreditHistoryUiAction.ReachEnd -> loadMore(retry = false)
            CreditHistoryUiAction.RetryLoadMore -> loadMore(retry = true)
        }
    }

    private fun load() {
        // A failure shows as the stale mark of the saved balance.
        viewModelScope.launch { refreshCredit() }
        viewModelScope.launch {
            val content = when (val result = getCreditEntries(null)) {
                is AppResult.Success -> firstPage(result.value)
                is AppResult.Failure -> CreditHistoryContent.Error(result.error)
            }
            _uiState.update { it.copy(content = content) }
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
        val items = _uiState.value.content as? CreditHistoryContent.Items ?: return
        val allowed = if (retry) items.loadMore is LoadMoreState.Error else items.loadMore == LoadMoreState.Idle
        if (!allowed) return
        show(items.copy(loadMore = LoadMoreState.Loading))
        viewModelScope.launch {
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
