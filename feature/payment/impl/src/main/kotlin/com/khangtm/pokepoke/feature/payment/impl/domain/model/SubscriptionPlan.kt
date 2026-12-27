package com.khangtm.pokepoke.feature.payment.impl.domain.model

/** A plan on sale (backend `docs/api.md` §19.1). */
internal data class SubscriptionPlan(val id: PlanId, val priceVnd: Long)
