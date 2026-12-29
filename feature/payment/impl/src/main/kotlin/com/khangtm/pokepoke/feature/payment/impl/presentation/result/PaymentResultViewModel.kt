package com.khangtm.pokepoke.feature.payment.impl.presentation.result

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.navigation.Navigator
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.onboarding.api.OnboardingNavKey
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentSuccess
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.CheckPaymentUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.DismissPaymentResultUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.ObservePaymentProgressUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.userId
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * The one place a successful payment is told, over whatever screen the app is on, for as long as the activity lives.
 * It also asks once about a payment left without a result, when the app is opened again or its user signs in; while the
 * payment screens are up, they do the asking.
 */
@HiltViewModel
internal class PaymentResultViewModel @Inject constructor(
    observeAuthState: ObserveAuthStateUseCase,
    checkPayment: CheckPaymentUseCase,
    observePaymentProgress: ObservePaymentProgressUseCase,
    private val dismissPaymentResult: DismissPaymentResultUseCase,
    navigator: Navigator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentResultUiState())
    val uiState: StateFlow<PaymentResultUiState> = _uiState.asStateFlow()

    private var success: PaymentSuccess? = null
    private var isWindowFocused = false
    private var isScreenAllowed = false

    /** The success whose dialog is open: the dialog itself takes the focus, and rotation keeps it. */
    private var openId: String? = null

    init {
        viewModelScope.launch {
            observeAuthState().map { it.userId() }.distinctUntilChanged().collect { userId ->
                // A failure keeps the payment: it is asked again.
                if (userId != null) checkPayment()
            }
        }
        viewModelScope.launch {
            observePaymentProgress().collect { result ->
                if (result is AppResult.Success) {
                    success = result.value.success
                    present()
                }
            }
        }
        viewModelScope.launch {
            snapshotFlow { navigator.backStack.lastOrNull() }.collect { key ->
                isScreenAllowed = key != null && key !is OnboardingNavKey
                present()
            }
        }
    }

    fun onAction(action: PaymentResultUiAction) {
        when (action) {
            is PaymentResultUiAction.WindowFocus -> {
                isWindowFocused = action.isFocused
                present()
            }
            PaymentResultUiAction.Dismiss -> _uiState.value.success?.let { told ->
                viewModelScope.launch { dismissPaymentResult(told.paymentId) }
            }
        }
    }

    /**
     * Opens the dialog only when nothing else has the focus: an in-app message or another dialog is over the app, or the
     * app is behind the payment page. The success waits.
     */
    private fun present() {
        val next = success
        if (next != null && isScreenAllowed && isWindowFocused) openId = next.paymentId
        _uiState.value = PaymentResultUiState(next?.takeIf { it.paymentId == openId && isScreenAllowed })
    }
}
