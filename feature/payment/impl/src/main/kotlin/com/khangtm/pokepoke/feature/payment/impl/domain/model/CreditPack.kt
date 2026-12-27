package com.khangtm.pokepoke.feature.payment.impl.domain.model

/** A credit pack on sale (backend `docs/api.md` §19.1). The app sends [id] back, never the price. */
internal data class CreditPack(val id: String, val credits: Int, val priceVnd: Long)
