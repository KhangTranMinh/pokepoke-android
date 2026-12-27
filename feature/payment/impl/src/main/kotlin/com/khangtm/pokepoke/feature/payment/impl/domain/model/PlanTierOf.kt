package com.khangtm.pokepoke.feature.payment.impl.domain.model

import com.khangtm.pokepoke.feature.payment.api.PlanTier

/** `canceled` and `past_due` still have the plan (backend `docs/api.md` §19.3). Null = it cannot be told. */
internal fun CurrentPlan.tier(): PlanTier? {
    val subscription = subscription ?: return PlanTier.NONE
    return when (subscription.status) {
        SubscriptionStatus.EXPIRED -> PlanTier.NONE
        SubscriptionStatus.UNKNOWN -> null
        else -> when (subscription.planId) {
            PlanId.MONTHLY -> PlanTier.MONTHLY
            PlanId.YEARLY -> PlanTier.YEARLY
            null -> null
        }
    }
}
