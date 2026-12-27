package com.khangtm.pokepoke.feature.payment.impl.domain.model

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

/** Every row of the table "buying a plan while having one", backend `docs/api.md` §19.2. */
class PlanOfferTest {

    private val plans = listOf(SubscriptionPlan(PlanId.MONTHLY, 1), SubscriptionPlan(PlanId.YEARLY, 2))

    private fun actions(status: SubscriptionStatus, planId: PlanId?, next: PlanId? = null): List<PlanAction> {
        val moment = Instant.EPOCH
        val subscription = Subscription(planId, status, moment, moment, null, next, null, testMode = false)
        return planOffers(plans, subscription).map { it.action }
    }

    private fun both(monthly: PlanAction, yearly: PlanAction) = listOf(monthly, yearly)

    @Test
    fun `without a plan, or after it ended, both can be bought`() {
        val expected = both(PlanAction.SUBSCRIBE, PlanAction.SUBSCRIBE)

        assertEquals(expected, planOffers(plans, null).map { it.action })
        assertEquals(expected, actions(SubscriptionStatus.EXPIRED, PlanId.YEARLY))
    }

    @Test
    fun `monthly can only go up, yearly goes down from the next period`() {
        listOf(SubscriptionStatus.ACTIVE, SubscriptionStatus.CANCELED).forEach { status ->
            assertEquals(both(PlanAction.NONE, PlanAction.UPGRADE), actions(status, PlanId.MONTHLY))
            assertEquals(both(PlanAction.CHANGE_AT_PERIOD_END, PlanAction.NONE), actions(status, PlanId.YEARLY))
            assertEquals(both(PlanAction.NONE, PlanAction.NONE), actions(status, PlanId.YEARLY, next = PlanId.MONTHLY))
        }
    }

    @Test
    fun `past due pays the owed period, and the other plan as when active`() {
        val status = SubscriptionStatus.PAST_DUE

        assertEquals(both(PlanAction.PAY_OWED, PlanAction.UPGRADE), actions(status, PlanId.MONTHLY))
        assertEquals(both(PlanAction.CHANGE_AT_PERIOD_END, PlanAction.PAY_OWED), actions(status, PlanId.YEARLY))
        assertEquals(
            both(PlanAction.PAY_OWED, PlanAction.CHANGE_AT_PERIOD_END),
            actions(status, PlanId.YEARLY, next = PlanId.MONTHLY),
        )
    }

    @Test
    fun `an unknown status or plan offers nothing`() {
        val nothing = both(PlanAction.NONE, PlanAction.NONE)

        assertEquals(nothing, actions(SubscriptionStatus.UNKNOWN, PlanId.MONTHLY))
        assertEquals(nothing, actions(SubscriptionStatus.ACTIVE, null))
    }
}
