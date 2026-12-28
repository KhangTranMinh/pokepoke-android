package com.khangtm.pokepoke.feature.payment.impl.presentation.payment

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

/** A payment still `processing` is asked for this often this many times, 60 seconds; after that more slowly. */
internal const val MAX_PROCESSING_POLLS = 20
internal const val SLOW_POLL_INTERVAL_MILLIS = 10_000L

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

    /** The screen is in front: only then is a `processing` payment followed. */
    private var isVisible = false

    init {
        scope.launch {
            observePaymentProgress().collect { result ->
                if (result is AppResult.Success) {
                    _state.update { it.copy(progress = result.value) }
                    // Also when the check at app start or another screen found it `processing`.
                    if (isVisible && _state.value.processing != null && polling?.isActive != true) poll()
                }
            }
        }
    }

    fun onAction(action: PaymentUiAction) {
        when (action) {
            is PaymentUiAction.Buy -> buy(action.productId, UUID.randomUUID().toString())
            PaymentUiAction.RetryPurchase ->
                _state.value.failure?.takeIf { it.canRetry }?.let { buy(it.productId, it.requestId) }
            PaymentUiAction.DismissFailure -> _state.update { it.copy(failure = null, noBrowser = false) }
            is PaymentUiAction.CheckoutOpened -> onCheckoutOpened(action.isOpen)
            PaymentUiAction.DismissResult -> scope.launch { dismissPaymentResult() }
        }
    }

    /** The screen came to the front. Coming back says nothing about the payment: the server is asked. */
    fun onResumed() {
        isVisible = true
        _state.update { it.copy(isPageOpen = false) }
        // A failure shows as the stale mark of the saved balance.
        scope.launch { refreshCredit() }
        check()
    }

    /** The screen left the front. The page of a payment covers it too: that payment is still asked for. */
    fun onPaused() {
        isVisible = false
        if (!_state.value.isPageOpen) polling?.cancel()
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
                    it.copy(buyingProductId = null, checkoutUrl = result.value)
                }
                is AppResult.Failure -> _state.update {
                    it.copy(buyingProductId = null, failure = PurchaseFailure(requestId, productId, result.error))
                }
            }
        }
    }

    private fun onCheckoutOpened(isOpen: Boolean) {
        _state.update { it.copy(checkoutUrl = null, isPageOpen = isOpen, noBrowser = !isOpen) }
        if (isOpen) poll()
    }

    private fun check() {
        scope.launch {
            // A failure says nothing: the payment is asked for again.
            checkPayment()
            if (isVisible && polling?.isActive != true) poll()
        }
    }

    /**
     * While the page is open, until the payment ends; with it closed, only as long as the payment is `processing` and
     * the screen is in front, more slowly after 60 seconds.
     */
    private fun poll() {
        polling?.cancel()
        polling = scope.launch {
            var processingPolls = 0
            while (true) {
                delay(if (processingPolls < MAX_PROCESSING_POLLS) POLL_INTERVAL_MILLIS else SLOW_POLL_INTERVAL_MILLIS)
                val state = _state.value
                if (state.progress.pending == null) break
                val isProcessing = state.processing != null
                if (!state.isPageOpen && (!isProcessing || !isVisible)) break
                // Behind its page for 60 seconds: asked again when the user is back.
                if (state.isPageOpen && processingPolls >= MAX_PROCESSING_POLLS) break
                if (isProcessing) processingPolls++
                checkPayment()
            }
        }
    }
}
