package com.khangtm.pokepoke.feature.payment.impl.domain.model

import java.time.Instant

/** One charge or refund (backend `docs/api.md` §19.4). */
internal data class PaymentTransaction(
    val id: String,
    val kind: TransactionKind,
    val productId: String,
    /** Negative on a refund. */
    val amountVnd: Long,
    val status: TransactionStatus,
    val failure: PaymentFailure?,
    val cardLast4: String?,
    /** What the pack is worth: a failed top-up carries it too. Show [creditChange]. */
    val credits: Int?,
    val periodStart: Instant?,
    val periodEnd: Instant?,
    val createdAt: Instant,
) {
    /** The credit this line really added or took back; null when it changed none. */
    val creditChange: Int? get() = credits.takeIf { status == TransactionStatus.SUCCEEDED }
}
