package com.khangtm.pokepoke.feature.payment.impl.presentation.topup

import com.khangtm.pokepoke.core.common.AppError
import com.khangtm.pokepoke.feature.payment.impl.domain.model.CreditPack
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.PaymentUiState
import com.khangtm.pokepoke.feature.payment.impl.presentation.payment.hasSections

internal sealed interface TopUpPacks {
    data object Loading : TopUpPacks
    data class Error(val error: AppError) : TopUpPacks
    data class Loaded(val packs: List<CreditPack>) : TopUpPacks
}

internal data class TopUpUiState(
    /** The `topup` flag: the packs are on sale. */
    val isEnabled: Boolean = false,
    val packs: TopUpPacks = TopUpPacks.Loading,
    val payment: PaymentUiState = PaymentUiState(),
) {
    /** A payment being processed or just succeeded stays on the page with the flag off. */
    val isShown: Boolean get() = isEnabled || payment.hasSections(plans = false)
}
