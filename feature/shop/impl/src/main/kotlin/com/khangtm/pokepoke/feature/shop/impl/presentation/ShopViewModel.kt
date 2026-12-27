package com.khangtm.pokepoke.feature.shop.impl.presentation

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
import com.khangtm.pokepoke.feature.shop.impl.domain.model.PaymentStatus
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.CheckPaymentUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.DismissPaymentResultUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.GetCreditPacksUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.ObservePaymentProgressUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.usecase.StartPaymentUseCase
import com.khangtm.pokepoke.feature.shop.impl.domain.userId
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal const val POLL_INTERVAL_MILLIS = 3_000L

/** A payment still `processing` is asked for this many times, 60 seconds; after that the user asks. */
internal const val MAX_PROCESSING_POLLS = 20

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class ShopViewModel @Inject constructor(
    private val getCreditPacks: GetCreditPacksUseCase,
    observePaymentProgress: ObservePaymentProgressUseCase,
    private val startPayment: StartPaymentUseCase,
    private val checkPayment: CheckPaymentUseCase,
    private val dismissPaymentResult: DismissPaymentResultUseCase,
    observeAuthState: ObserveAuthStateUseCase,
    observeFeatureEnabled: ObserveFeatureEnabledUseCase,
    observeCreditBalance: ObserveCreditBalanceUseCase,
    private val refreshCredit: RefreshCreditUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ShopUiState())
    val uiState: StateFlow<ShopUiState> = _uiState.asStateFlow()

    private var polling: Job? = null

    init {
        // Signed out or another user: the screen is about nobody any more.
        viewModelScope.launch {
            val userIds = observeAuthState().map { it.userId() }
            val owner = userIds.first()
            userIds.first { it == null || it != owner }
            polling?.cancel()
            navigator.execute(NavRequest.ResetTo(listOf(ProfileNavKey)))
        }
        viewModelScope.launch {
            observePaymentProgress().collect { result ->
                if (result is AppResult.Success) _uiState.update { it.copy(progress = result.value) }
            }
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
        loadPacks()
    }

    fun onAction(action: ShopUiAction) {
        when (action) {
            ShopUiAction.Back -> navigator.goBack()
            ShopUiAction.Reload -> if (_uiState.value.packs is ShopPacks.Error) loadPacks()
            ShopUiAction.Resumed -> onResumed()
            is ShopUiAction.Buy -> buy(action.productId, UUID.randomUUID().toString())
            ShopUiAction.RetryPurchase -> _uiState.value.failure?.let { buy(it.productId, it.requestId) }
            ShopUiAction.DismissFailure -> _uiState.update { it.copy(failure = null) }
            is ShopUiAction.CheckoutOpened -> onCheckoutOpened(action.isOpen)
            ShopUiAction.ContinuePayment -> continuePayment()
            ShopUiAction.CheckAgain -> if (!_uiState.value.isChecking) check()
            ShopUiAction.DismissResult -> viewModelScope.launch { dismissPaymentResult() }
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

    /** Coming back says nothing about the payment: the server is asked. */
    private fun onResumed() {
        _uiState.update { it.copy(isPageOpen = false) }
        // A failure shows as the stale mark of the saved balance.
        viewModelScope.launch { refreshCredit() }
        check()
    }

    private fun buy(productId: String, requestId: String) {
        if (!_uiState.value.canBuy) return
        // Set before any suspension: a second press sends nothing.
        _uiState.update { it.copy(buyingProductId = productId, failure = null, noBrowser = false) }
        viewModelScope.launch {
            when (val result = startPayment(requestId, productId)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(buyingProductId = null, checkoutUrl = result.value, checkFailed = false)
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(buyingProductId = null, failure = PurchaseFailure(requestId, productId, result.error))
                }
            }
        }
    }

    private fun continuePayment() {
        val state = _uiState.value
        val pending = state.progress.pending ?: return
        if (state.isPageOpen) return
        _uiState.update { it.copy(checkoutUrl = pending.checkoutUrl, noBrowser = false) }
    }

    private fun onCheckoutOpened(isOpen: Boolean) {
        _uiState.update { it.copy(checkoutUrl = null, isPageOpen = isOpen, noBrowser = !isOpen) }
        if (isOpen) poll()
    }

    private fun check() {
        viewModelScope.launch {
            ask()
            if (polling?.isActive != true) poll()
        }
    }

    private suspend fun ask() {
        _uiState.update { it.copy(isChecking = true) }
        val result = checkPayment()
        _uiState.update { it.copy(isChecking = false, checkFailed = result is AppResult.Failure) }
    }

    /** While the page is open, until the payment ends; with it closed, only as long as the payment is `processing`. */
    private fun poll() {
        polling?.cancel()
        polling = viewModelScope.launch {
            var processingPolls = 0
            while (true) {
                delay(POLL_INTERVAL_MILLIS)
                val state = _uiState.value
                if (state.progress.pending == null) break
                val isProcessing = state.progress.latest?.status == PaymentStatus.PROCESSING
                if (!state.isPageOpen && !isProcessing) break
                if (isProcessing && ++processingPolls > MAX_PROCESSING_POLLS) break
                ask()
            }
        }
    }
}
