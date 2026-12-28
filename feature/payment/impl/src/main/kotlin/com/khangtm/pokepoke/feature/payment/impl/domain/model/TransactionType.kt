package com.khangtm.pokepoke.feature.payment.impl.domain.model

/** The two histories of payments; a refund is in the one of what was refunded (backend `docs/api.md` §19.4). */
internal enum class TransactionType { TOPUP, SUBSCRIPTION }
