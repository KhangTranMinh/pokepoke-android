package com.khangtm.pokepoke.feature.payment.impl.presentation.payment

import com.khangtm.pokepoke.feature.payment.impl.domain.isOutdatedPlan
import com.khangtm.pokepoke.core.common.AppError

/** A press on "buy" that got no payment; trying again sends the same [requestId], so it cannot pay twice. */
internal data class PurchaseFailure(val requestId: String, val productId: String, val credits: Int?, val error: AppError) {
    /** "Already subscribed" stays refused however often it is sent. */
    val canRetry: Boolean get() = !error.isOutdatedPlan
}
