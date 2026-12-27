package com.khangtm.pokepoke.feature.payment.impl.data.repository

import com.khangtm.pokepoke.feature.payment.impl.FakePaymentApi
import com.khangtm.pokepoke.feature.payment.impl.FakeSubscriptionApi
import com.khangtm.pokepoke.feature.payment.impl.FakeSubscriptionApi.Companion.plan
import com.khangtm.pokepoke.feature.payment.impl.data.remote.BenefitDto
import com.khangtm.pokepoke.feature.payment.impl.data.remote.PlanDto
import com.khangtm.pokepoke.feature.payment.impl.domain.model.BenefitKey
import com.khangtm.pokepoke.feature.payment.impl.domain.model.CurrentPlan
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.payment.impl.domain.model.SubscriptionStatus
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import java.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SubscriptionRepositoryImplTest {

    private val paymentApi = FakePaymentApi()
    private val api = FakeSubscriptionApi()
    private val repository = SubscriptionRepositoryImpl(paymentApi, api, HttpErrorCodeParser.None)

    private suspend fun current(userId: String = "u1"): CurrentPlan? =
        (repository.observe(userId).first() as DataResult.Success).value

    private fun benefit(key: String, values: String, platforms: String = """["android"]""") =
        BenefitDto(key, Json.parseToJsonElement(platforms), Json.parseToJsonElement(values))

    @Test
    fun `unknown plans and benefits, and oddly shaped ones, are dropped`() = runTest {
        val numbers = """{"free":0,"monthly":1,"yearly":-1}"""
        paymentApi.plans = listOf(
            PlanDto("monthly", JsonPrimitive(99_000)),
            PlanDto("weekly", JsonPrimitive(1)),
            PlanDto("yearly", JsonPrimitive("990000")),
            PlanDto(null, null),
        )
        paymentApi.benefits = listOf(
            benefit("quiz_retries", numbers),
            benefit("brand_new", numbers),
            benefit("themes", """{"free":"none","monthly":1,"yearly":2}"""),
            benefit("avatar_frames", """[1,2]"""),
            benefit("app_icons", numbers, platforms = """"ios""""),
        )

        val plans = (repository.getPlans() as DataResult.Success).value

        assertEquals(listOf(PlanId.MONTHLY), plans.plans.map { it.id })
        assertEquals(listOf(BenefitKey.QUIZ_RETRIES, BenefitKey.APP_ICONS), plans.benefits.map { it.key })
        assertEquals(listOf(true, false), plans.benefits.map { it.isAvailableHere })
    }

    @Test
    fun `the plan is kept for the user it was asked for`() = runTest {
        assertNull(current())
        api.current = plan("past_due", testMode = true).copy(graceEndsAt = "2027-02-23T08:01:00Z", nextPlanId = "yearly")

        repository.refresh("u1") { "u1" }

        val subscription = current()!!.subscription!!
        assertEquals(SubscriptionStatus.PAST_DUE, subscription.status)
        assertEquals(PlanId.YEARLY, subscription.nextPlanId)
        assertEquals(Instant.parse("2027-02-23T08:01:00Z"), subscription.deadline)
        assertTrue(subscription.testMode)
        assertNull(current("u2"))
    }

    @Test
    fun `never bought, an unknown status and an unknown plan`() = runTest {
        repository.refresh("u1") { "u1" }
        assertEquals(CurrentPlan(null), current())

        api.current = plan("paused", planId = "weekly")
        repository.refresh("u1") { "u1" }

        val subscription = current()!!.subscription!!
        assertEquals(SubscriptionStatus.UNKNOWN, subscription.status)
        assertNull(subscription.planId)
        assertNull(subscription.deadline)
    }

    @Test
    fun `an answer for a user no longer signed in is dropped`() = runTest {
        api.current = plan()

        repository.refresh("u1") { "u2" }

        assertNull(current())
    }

    @Test
    fun `an answer asked before a change does not undo it`() = runTest {
        api.current = plan()
        val gate = CompletableDeferred<Unit>()
        api.gate = gate
        val slow = async { repository.refresh("u1") { "u1" } }
        runCurrent()
        api.gate = null

        repository.cancel("u1") { "u1" }
        gate.complete(Unit)
        slow.await()

        assertEquals(SubscriptionStatus.CANCELED, current()!!.subscription!!.status)
    }

    @Test
    fun `clearing forgets the plan, also against an answer still on its way`() = runTest {
        api.current = plan()
        val gate = CompletableDeferred<Unit>()
        api.gate = gate
        val slow = async { repository.refresh("u1") { "u1" } }
        runCurrent()

        repository.clear()
        gate.complete(Unit)
        slow.await()

        assertNull(current())
    }

    @Test
    fun `a date that cannot be read is an error, not a plan`() = runTest {
        api.current = plan().copy(currentPeriodEnd = "soon")

        val result = repository.refresh("u1") { "u1" }

        assertTrue(result is DataResult.Failure)
        assertNull(current())
    }

    @Test
    fun `a change of the plan is counted, reading the same plan again is not`() = runTest {
        repository.refresh("u1") { "u1" }
        repository.refresh("u1") { "u1" }
        assertEquals(0, repository.planChangeCount)

        api.current = plan("active")
        repository.refresh("u1") { "u1" }
        repository.refresh("u1") { "u1" }
        assertEquals(1, repository.planChangeCount)

        api.current = plan("expired")
        repository.refresh("u1") { "u1" }
        assertEquals(2, repository.planChangeCount)
    }

    @Test
    fun `a payment that ended is counted once, also when the plan was never read`() = runTest {
        repository.countPlanChange(since = 0)
        repository.countPlanChange(since = 0)

        assertEquals(1, repository.planChangeCount)
    }
}
