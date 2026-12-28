package com.khangtm.pokepoke.feature.payment.impl.presentation.topup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.awaitOwnerGone
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.CheckPaymentUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.DismissPaymentResultUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.GetCreditPacksUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.ObservePaymentProgressUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.StartPaymentUseCase
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The top-up part of the Credit page: the packs and the payment. Leaving after a sign out is the page's job. */
@HiltViewModel
internal class TopUpViewModel @Inject constructor(
    private val getCreditPacks: GetCreditPacksUseCase,
    observePaymentProgress: ObservePaymentProgressUseCase,
    startPayment: StartPaymentUseCase,
    checkPayment: CheckPaymentUseCase,
    dismissPaymentResult: DismissPaymentResultUseCase,
    observeAuthState: ObserveAuthStateUseCase,
    observeFeatureEnabled: ObserveFeatureEnabledUseCase,
    refreshCredit: RefreshCreditUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TopUpUiState())
    val uiState: StateFlow<TopUpUiState> = _uiState.asStateFlow()

    private val payments = PaymentFlow(
        viewModelScope, observePaymentProgress, startPayment, checkPayment, dismissPaymentResult, refreshCredit,
    )

    private var packsLoad: Job? = null

    init {
        viewModelScope.launch {
            observeAuthState.awaitOwnerGone()
            payments.stop()
        }
        viewModelScope.launch {
            payments.state.collect { payment -> _uiState.update { it.copy(payment = payment) } }
        }
        viewModelScope.launch {
            observeFeatureEnabled(AppFeature.TOPUP)
                .map { (it as? AppResult.Success)?.value == true }
                .distinctUntilChanged()
                .collect { enabled ->
                    _uiState.update { it.copy(isEnabled = enabled) }
                    if (enabled && _uiState.value.packs !is TopUpPacks.Loaded) loadPacks()
                }
        }
    }

    fun onAction(action: TopUpUiAction) {
        when (action) {
            TopUpUiAction.Reload -> if (_uiState.value.packs is TopUpPacks.Error) loadPacks()
            TopUpUiAction.Resumed -> payments.onResumed()
            TopUpUiAction.Paused -> payments.onPaused()
            is TopUpUiAction.Payment -> payments.onAction(action.action)
        }
    }

    private fun loadPacks() {
        if (packsLoad?.isActive == true) return
        _uiState.update { it.copy(packs = TopUpPacks.Loading) }
        packsLoad = viewModelScope.launch {
            val packs = when (val result = getCreditPacks()) {
                is AppResult.Success -> TopUpPacks.Loaded(result.value)
                is AppResult.Failure -> TopUpPacks.Error(result.error)
            }
            _uiState.update { it.copy(packs = packs) }
        }
    }
}
