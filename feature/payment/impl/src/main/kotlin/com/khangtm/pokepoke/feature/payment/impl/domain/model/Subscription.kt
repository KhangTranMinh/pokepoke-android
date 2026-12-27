package com.khangtm.pokepoke.feature.payment.impl.domain.model

import java.time.Instant

/** The plan of the user (backend `docs/api.md` §19.3). A null [planId] is a plan this version does not know. */
internal data class Subscription(
    val planId: PlanId?,
    val status: SubscriptionStatus,
    val currentPeriodStart: Instant,
    val currentPeriodEnd: Instant,
    /** Only while past due. */
    val graceEndsAt: Instant?,
    /** Only while a change of plan is waiting. */
    val nextPlanId: PlanId?,
    val cardLast4: String?,
    /** The running period is a test one: minutes instead of months. */
    val testMode: Boolean,
) {
    /** When the server changes the status next; null = it has ended, or the status is unknown. */
    val deadline: Instant?
        get() = when (status) {
            SubscriptionStatus.ACTIVE, SubscriptionStatus.CANCELED -> currentPeriodEnd
            SubscriptionStatus.PAST_DUE -> graceEndsAt ?: currentPeriodEnd
            SubscriptionStatus.EXPIRED, SubscriptionStatus.UNKNOWN -> null
        }
}
