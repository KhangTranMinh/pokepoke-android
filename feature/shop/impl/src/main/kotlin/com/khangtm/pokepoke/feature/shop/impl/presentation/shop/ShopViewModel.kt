package com.khangtm.pokepoke.feature.shop.impl.presentation.shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.NavRequest
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.credit.api.ObserveCreditBalanceUseCase
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.featureflag.api.AppFeature
import com.khangtm.pokepoke.feature.featureflag.api.ObserveFeatureEnabledUseCase
import com.khangtm.pokepoke.feature.profile.api.ProfileNavKey
import com.khangtm.pokepoke.feature.shop.api.SubscriptionNavKey
import com.khangtm.pokepoke.feature.shop.api.TransactionsNavKey
import com.khangtm.pokepoke.feature.shop.impl.domain.awaitOwnerGone
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.CheckPaymentUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.DismissPaymentResultUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.GetCreditPacksUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ObservePaymentProgressUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.StartPaymentUseCase
import com.khangtm.pokepoke.feature.shop.impl.presentation.payment.PaymentFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class ShopViewModel @Inject constructor(
    private val getCreditPacks: GetCreditPacksUseCase,
    observePaymentProgress: ObservePaymentProgressUseCase,
    startPayment: StartPaymentUseCase,
    checkPayment: CheckPaymentUseCase,
    dismissPaymentResult: DismissPaymentResultUseCase,
    observeAuthState: ObserveAuthStateUseCase,
    observeFeatureEnabled: ObserveFeatureEnabledUseCase,
    observeCreditBalance: ObserveCreditBalanceUseCase,
    refreshCredit: RefreshCreditUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ShopUiState())
    val uiState: StateFlow<ShopUiState> = _uiState.asStateFlow()

    private val payments = PaymentFlow(
        viewModelScope, observePaymentProgress, startPayment, checkPayment, dismissPaymentResult, refreshCredit,
    )

    init {
        viewModelScope.launch {
            observeAuthState.awaitOwnerGone()
            payments.stop()
            navigator.execute(NavRequest.ResetTo(listOf(ProfileNavKey)))
        }
        viewModelScope.launch {
            payments.state.collect { payment -> _uiState.update { it.copy(payment = payment) } }
        }
        viewModelScope.launch {
            observeFeatureEnabled(AppFeature.CREDIT_BALANCE)
                .map { (it as? AppResult.Success)?.value == true }
                .distinctUntilChanged()
                .flatMapLatest { enabled ->
                    if (enabled) observeCreditBalance().map { (it as? AppResult.Success)?.value } else flowOf(null)
                }
                .collect { balance -> _uiState.update { it.copy(balance = balance) } }
        }
        viewModelScope.launch {
            observeFeatureEnabled(AppFeature.SUBSCRIPTION).collect { enabled ->
                _uiState.update { it.copy(showSubscription = (enabled as? AppResult.Success)?.value == true) }
            }
        }
        loadPacks()
    }

    fun onAction(action: ShopUiAction) {
        when (action) {
            ShopUiAction.OpenTransactions -> navigator.execute(NavRequest.Push(TransactionsNavKey))
            ShopUiAction.Back -> navigator.goBack()
            ShopUiAction.Reload -> if (_uiState.value.packs is ShopPacks.Error) loadPacks()
            ShopUiAction.Resumed -> payments.onResumed()
            ShopUiAction.OpenSubscription -> navigator.execute(NavRequest.Push(SubscriptionNavKey))
            is ShopUiAction.Payment -> payments.onAction(action.action)
        }
    }

    private fun loadPacks() {
        _uiState.update { it.copy(packs = ShopPacks.Loading) }
        viewModelScope.launch {
            val packs = when (val result = getCreditPacks()) {
                is AppResult.Success -> ShopPacks.Loaded(result.value)
                is AppResult.Failure -> ShopPacks.Error(result.error)
            }
            _uiState.update { it.copy(packs = packs) }
        }
    }
}
