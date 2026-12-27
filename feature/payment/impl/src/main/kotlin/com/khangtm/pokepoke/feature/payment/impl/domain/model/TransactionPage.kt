package com.khangtm.pokepoke.feature.payment.impl.domain.model

/** Newest first. [nextCursor] is sent back unchanged; null on the last page. */
internal data class TransactionPage(val items: List<PaymentTransaction>, val nextCursor: String?)
