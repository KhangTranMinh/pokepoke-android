package com.khangtm.pokepoke.feature.payment.impl.domain.model

/** Where the payments of one user stand. */
internal data class PaymentProgress(
    val pending: PendingPayment? = null,
    /** The last answer about [pending]; null = the server was not asked yet. */
    val latest: Payment? = null,
    /** The payment that just ended, until the user dismisses it. */
    val result: Payment? = null,
)
