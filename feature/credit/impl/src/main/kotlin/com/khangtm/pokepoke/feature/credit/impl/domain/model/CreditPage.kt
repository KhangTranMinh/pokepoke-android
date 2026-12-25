package com.khangtm.pokepoke.feature.credit.impl.domain.model

/** [nextCursor] is opaque and `null` on the last page. */
internal data class CreditPage(val entries: List<CreditEntry>, val nextCursor: String?)
