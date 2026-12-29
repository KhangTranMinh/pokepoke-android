package com.khangtm.pokepoke.feature.payment.impl.presentation.result

import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentSuccess

internal data class PaymentResultUiState(
    /** The success the dialog tells now; null = no dialog. */
    val success: PaymentSuccess? = null,
)
