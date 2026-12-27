package com.khangtm.pokepoke.feature.payment.impl.presentation.payment

import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentStatus
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.CheckPaymentUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.DismissPaymentResultUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.ObservePaymentProgressUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.StartPaymentUseCase
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal const val POLL_INTERVAL_MILLIS = 3_000L

/** A payment still `processing` is asked for this many times, 60 seconds; after that the user asks. */
internal const val MAX_PROCESSING_POLLS = 20

/**
 * Paying for a product from a screen: one press, one payment; the page; asking the server how it went. Each screen of
 * the payment feature owns one, in its view model's [scope]; what is pending or just ended is shared through the repository.
 */
internal class PaymentFlow(
    private val scope: CoroutineScope,
    observePaymentProgress: ObservePaymentProgressUseCase,
    private val startPayment: StartPaymentUseCase,
    private val checkPayment: CheckPaymentUseCase,
    private val dismissPaymentResult: DismissPaymentResultUseCase,
    private val refreshCredit: RefreshCreditUseCase,
) {
    private val _state = MutableStateFlow(PaymentUiState())
    val state: StateFlow<PaymentUiState> = _state.asStateFlow()

    private var polling: Job? = null

    init {
        scope.launch {
            observePaymentProgress().collect { result ->
                if (result is AppResult.Success) _state.update { it.copy(progress = result.value) }
            }
        }
    }

    fun onAction(action: PaymentUiAction) {
        when (action) {
            is PaymentUiAction.Buy -> buy(action.productId, UUID.randomUUID().toString())
            PaymentUiAction.RetryPurchase ->
                _state.value.failure?.takeIf { it.canRetry }?.let { buy(it.productId, it.requestId) }
            PaymentUiAction.DismissFailure -> _state.update { it.copy(failure = null) }
            is PaymentUiAction.CheckoutOpened -> onCheckoutOpened(action.isOpen)
            PaymentUiAction.ContinuePayment -> continuePayment()
            PaymentUiAction.CheckAgain -> if (!_state.value.isChecking) check()
            PaymentUiAction.DismissResult -> scope.launch { dismissPaymentResult() }
        }
    }

    /** The screen came to the front. Coming back says nothing about the payment: the server is asked. */
    fun onResumed() {
        _state.update { it.copy(isPageOpen = false) }
        // A failure shows as the stale mark of the saved balance.
        scope.launch { refreshCredit() }
        check()
    }

    /** The screen is about nobody any more. */
    fun stop() {
        polling?.cancel()
    }

    private fun buy(productId: String, requestId: String) {
        if (!_state.value.canBuy) return
        // Set before any suspension: a second press sends nothing.
        _state.update { it.copy(buyingProductId = productId, failure = null, noBrowser = false) }
        scope.launch {
            when (val result = startPayment(requestId, productId)) {
                is AppResult.Success -> _state.update {
                    it.copy(buyingProductId = null, checkoutUrl = result.value, checkFailed = false)
                }
                is AppResult.Failure -> _state.update {
                    it.copy(buyingProductId = null, failure = PurchaseFailure(requestId, productId, result.error))
                }
            }
        }
    }

    private fun continuePayment() {
        val state = _state.value
        val pending = state.progress.pending ?: return
        if (state.isPageOpen) return
        _state.update { it.copy(checkoutUrl = pending.checkoutUrl, noBrowser = false) }
    }

    private fun onCheckoutOpened(isOpen: Boolean) {
        _state.update { it.copy(checkoutUrl = null, isPageOpen = isOpen, noBrowser = !isOpen) }
        if (isOpen) poll()
    }

    private fun check() {
        scope.launch {
            ask()
            if (polling?.isActive != true) poll()
        }
    }

    private suspend fun ask() {
        _state.update { it.copy(isChecking = true) }
        val result = checkPayment()
        _state.update { it.copy(isChecking = false, checkFailed = result is AppResult.Failure) }
    }

    /** While the page is open, until the payment ends; with it closed, only as long as the payment is `processing`. */
    private fun poll() {
        polling?.cancel()
        polling = scope.launch {
            var processingPolls = 0
            while (true) {
                delay(POLL_INTERVAL_MILLIS)
                val state = _state.value
                if (state.progress.pending == null) break
                val isProcessing = state.progress.latest?.status == PaymentStatus.PROCESSING
                if (!state.isPageOpen && !isProcessing) break
                if (isProcessing && ++processingPolls > MAX_PROCESSING_POLLS) break
                ask()
            }
        }
    }
}
