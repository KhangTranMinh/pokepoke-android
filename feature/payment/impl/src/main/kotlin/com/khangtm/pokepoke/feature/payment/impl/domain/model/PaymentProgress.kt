package com.khangtm.pokepoke.feature.payment.impl.domain.model

/** Where the payments of one user stand. */
internal data class PaymentProgress(
    val pending: PendingPayment? = null,
    /** The last answer about [pending]; null = the server was not asked yet. */
    val latest: Payment? = null,
    /** The oldest success not told yet. A payment that ended any other way is not told. */
    val success: PaymentSuccess? = null,
)
