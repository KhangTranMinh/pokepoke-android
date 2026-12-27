package com.khangtm.pokepoke.feature.payment.impl.presentation.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.usecase.CheckPaymentUseCase
import com.khangtm.pokepoke.feature.payment.impl.domain.userId
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Asks once about a payment left without a result, when the app is opened again or its user signs in. While the payment feature is
 * on screen, its screens do the asking.
 */
@HiltViewModel
internal class PendingPaymentViewModel @Inject constructor(
    observeAuthState: ObserveAuthStateUseCase,
    checkPayment: CheckPaymentUseCase,
) : ViewModel() {
    init {
        viewModelScope.launch {
            observeAuthState().map { it.userId() }.distinctUntilChanged().collect { userId ->
                // A failure keeps the payment: it is asked again.
                if (userId != null) checkPayment()
            }
        }
    }
}
