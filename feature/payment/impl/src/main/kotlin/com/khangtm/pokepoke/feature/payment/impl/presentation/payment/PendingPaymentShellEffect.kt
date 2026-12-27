package com.khangtm.pokepoke.feature.payment.impl.presentation.payment

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.khangtm.pokepoke.feature.main.api.ShellEffect

/** Keeps [PendingPaymentViewModel] alive while the app shows its screens. */
internal object PendingPaymentShellEffect : ShellEffect {
    @Composable
    override fun Content(isNavigationBarVisible: Boolean) {
        hiltViewModel<PendingPaymentViewModel>()
    }
}
