package com.khangtm.pokepoke.feature.payment.impl.domain.model

/** `payment.status` of backend `docs/api.md` §19.2. A value this version does not know counts as [PENDING]. */
internal enum class PaymentStatus {
    PENDING,
    PROCESSING,
    SUCCEEDED,
    CANCELED,
    EXPIRED;

    /** Nothing more will happen: the app stops asking. */
    val isFinal: Boolean get() = this == SUCCEEDED || this == CANCELED || this == EXPIRED
}
