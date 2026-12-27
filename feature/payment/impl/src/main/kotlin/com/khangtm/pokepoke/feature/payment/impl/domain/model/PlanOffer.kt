package com.khangtm.pokepoke.feature.payment.impl.domain.model

/** What pressing a plan does (backend `docs/api.md` §19.2, "buying a plan while having one"). */
internal enum class PlanAction {
    /** No plan yet: pay. */
    SUBSCRIBE,

    /** Month to year: pay, changes at once. */
    UPGRADE,

    /** Past due: pay the owed period with a new card. */
    PAY_OWED,

    /** Year to month, or back to the current plan: `plan-change`, nothing is paid now. */
    CHANGE_AT_PERIOD_END,

    NONE,
}

internal data class PlanOffer(val plan: SubscriptionPlan, val action: PlanAction)

internal fun planOffers(plans: List<SubscriptionPlan>, subscription: Subscription?): List<PlanOffer> =
    plans.map { PlanOffer(it, actionFor(it.id, subscription)) }

private fun actionFor(planId: PlanId, subscription: Subscription?): PlanAction {
    if (subscription == null || subscription.status == SubscriptionStatus.EXPIRED) return PlanAction.SUBSCRIBE
    if (subscription.status == SubscriptionStatus.UNKNOWN) return PlanAction.NONE
    val isPastDue = subscription.status == SubscriptionStatus.PAST_DUE
    val current = subscription.planId
    val next = subscription.nextPlanId
    return when {
        // The owed period is the one of the waiting plan, if there is one.
        isPastDue && planId == (next ?: current) -> PlanAction.PAY_OWED
        planId == current -> if (isPastDue && next != null) PlanAction.CHANGE_AT_PERIOD_END else PlanAction.NONE
        planId == next -> PlanAction.NONE
        current == PlanId.MONTHLY && planId == PlanId.YEARLY -> PlanAction.UPGRADE
        current == PlanId.YEARLY && planId == PlanId.MONTHLY -> PlanAction.CHANGE_AT_PERIOD_END
        else -> PlanAction.NONE
    }
}
