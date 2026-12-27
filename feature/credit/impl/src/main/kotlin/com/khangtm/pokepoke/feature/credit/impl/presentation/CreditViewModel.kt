package com.khangtm.pokepoke.feature.credit.impl.presentation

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
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.ui.common.LoadMoreState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
internal class CreditViewModel @Inject constructor(
    private val observeCreditBalance: ObserveCreditBalanceUseCase,
    private val refreshCredit: RefreshCreditUseCase,
    private val getCreditEntries: GetCreditEntriesUseCase,
    observeAuthState: ObserveAuthStateUseCase,
    observeFeatureEnabled: ObserveFeatureEnabledUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreditUiState())
    val uiState: StateFlow<CreditUiState> = _uiState.asStateFlow()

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
        viewModelScope.launch {
            observeFeatureEnabled(AppFeature.CREDIT_BALANCE)
                .map { (it as? AppResult.Success)?.value == true }
                .distinctUntilChanged()
                .collectLatest { enabled -> if (enabled) followCredit() else hideCredit() }
        }
    }

    /** The balance, and the history again each time the balance changes: a top-up, a quiz answer, a chat question. */
    private suspend fun followCredit() {
        show(CreditHistoryContent.Loading)
        load()
        var seen: Int? = null
        observeCreditBalance().collect { result ->
            if (result !is AppResult.Success) return@collect
            _uiState.update { it.copy(balance = result.value) }
            val balance = result.value?.balance ?: return@collect
            if (seen != null && seen != balance) loadFirstPage()
            seen = balance
        }
    }

    private fun hideCredit() {
        firstPageLoad?.cancel()
        nextPageLoad?.cancel()
        _uiState.value = CreditUiState()
    }

    fun onAction(action: CreditUiAction) {
        when (action) {
            CreditUiAction.Back -> navigator.goBack()
            CreditUiAction.Retry -> if (_uiState.value.history is CreditHistoryContent.Error) {
                show(CreditHistoryContent.Loading)
                load()
            }
            CreditUiAction.ReachEnd -> loadMore(retry = false)
            CreditUiAction.RetryLoadMore -> loadMore(retry = true)
        }
    }

    private fun load() {
        // A failure shows as the stale mark of the saved balance.
        viewModelScope.launch { refreshCredit() }
        loadFirstPage()
    }

    /** A failure keeps the entries already shown. */
    private fun loadFirstPage() {
        firstPageLoad?.cancel()
        firstPageLoad = viewModelScope.launch {
            val result = getCreditEntries(null)
            // A next page asked for meanwhile belongs to the list being replaced.
            nextPageLoad?.cancel()
            val shown = _uiState.value.history as? CreditHistoryContent.Items
            show(
                when {
                    result is AppResult.Success -> firstPage(result.value)
                    shown != null -> shown.copy(
                        loadMore = if (nextCursor == null) LoadMoreState.EndReached else LoadMoreState.Idle,
                    )
                    else -> CreditHistoryContent.Error((result as AppResult.Failure).error)
                },
            )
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
        val items = _uiState.value.history as? CreditHistoryContent.Items ?: return
        val allowed = if (retry) items.loadMore is LoadMoreState.Error else items.loadMore == LoadMoreState.Idle
        if (!allowed) return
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

    private fun show(history: CreditHistoryContent) = _uiState.update { it.copy(history = history) }
}
