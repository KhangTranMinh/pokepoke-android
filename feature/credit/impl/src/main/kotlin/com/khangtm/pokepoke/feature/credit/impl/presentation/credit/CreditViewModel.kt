package com.khangtm.pokepoke.feature.credit.impl.presentation.credit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.credit.api.CreditHistoryNavKey
import com.khangtm.pokepoke.feature.credit.api.ObserveCreditBalanceUseCase
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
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
    observeAuthState: ObserveAuthStateUseCase,
    observeFeatureEnabled: ObserveFeatureEnabledUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreditUiState())
    val uiState: StateFlow<CreditUiState> = _uiState.asStateFlow()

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
                .collectLatest { enabled -> if (enabled) followBalance() else _uiState.value = CreditUiState() }
        }
    }

    private suspend fun followBalance() {
        _uiState.update { it.copy(showsHistory = true) }
        // A failure shows as the stale mark of the saved balance.
        viewModelScope.launch { refreshCredit() }
        observeCreditBalance().collect { result ->
            if (result is AppResult.Success) _uiState.update { it.copy(balance = result.value) }
        }
    }

    fun onAction(action: CreditUiAction) {
        when (action) {
            CreditUiAction.Back -> navigator.goBack()
            CreditUiAction.OpenHistory -> navigator.execute(NavRequest.Push(CreditHistoryNavKey))
        }
    }
}
