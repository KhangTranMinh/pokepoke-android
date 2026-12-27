package com.khangtm.pokepoke.feature.payment.impl.data.repository

import com.khangtm.pokepoke.core.common.DataError
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.asDataResult
import com.khangtm.pokepoke.core.common.dataResultOf
import com.khangtm.pokepoke.core.network.HttpErrorCodeParser
import com.khangtm.pokepoke.core.network.toNetworkDataError
import com.khangtm.pokepoke.feature.payment.impl.data.remote.BenefitDto
import com.khangtm.pokepoke.feature.payment.impl.data.remote.PlanChangeBody
import com.khangtm.pokepoke.feature.payment.impl.data.remote.PlanDto
import com.khangtm.pokepoke.feature.payment.impl.data.remote.PaymentApi
import com.khangtm.pokepoke.feature.payment.impl.data.remote.SubscriptionApi
import com.khangtm.pokepoke.feature.payment.impl.data.remote.SubscriptionDto
import com.khangtm.pokepoke.feature.payment.impl.data.remote.SubscriptionResponseDto
import com.khangtm.pokepoke.feature.payment.impl.domain.model.BenefitKey
import com.khangtm.pokepoke.feature.payment.impl.domain.model.CurrentPlan
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanBenefit
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentPlans
import com.khangtm.pokepoke.feature.payment.impl.domain.model.Subscription
import com.khangtm.pokepoke.feature.payment.impl.domain.model.SubscriptionPlan
import com.khangtm.pokepoke.feature.payment.impl.domain.model.SubscriptionStatus
import com.khangtm.pokepoke.feature.payment.impl.domain.repository.SubscriptionRepository
import java.time.Instant
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull

/** Must be a singleton: the last answer lives in memory. */
internal class SubscriptionRepositoryImpl @Inject constructor(
    private val paymentApi: PaymentApi,
    private val api: SubscriptionApi,
    private val errorCodeParser: HttpErrorCodeParser,
) : SubscriptionRepository {

    private data class Known(val userId: String, val plan: CurrentPlan)

    private val known = MutableStateFlow<Known?>(null)

    private val changes = MutableStateFlow(0)

    override fun observePlanChanges(): Flow<DataResult<Int>> = changes.asDataResult { DataError.Unexpected(it) }

    override val planChangeCount: Int get() = changes.value

    override fun countPlanChange(since: Int) {
        changes.compareAndSet(since, since + 1)
    }

    /** Orders the answers: a request made before a newer answer was kept must not replace it. */
    private val issued = AtomicLong()
    private var kept = 0L
    private val lock = Mutex()

    override suspend fun getPlans(): DataResult<PaymentPlans> = dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
        val catalog = paymentApi.catalog()
        PaymentPlans(catalog.plans.mapNotNull { it.toPlan() }, catalog.benefits.mapNotNull { it.toBenefit() })
    }

    override fun observe(userId: String): Flow<DataResult<CurrentPlan?>> =
        known.map { it?.takeIf { known -> known.userId == userId }?.plan }
            .asDataResult { DataError.Unexpected(it) }

    override suspend fun refresh(userId: String, currentUserId: suspend () -> String?): DataResult<Unit> {
        val asked = issued.incrementAndGet()
        return dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
            keep(userId, currentUserId, api.subscription()) { asked }
        }
    }

    override suspend fun cancel(userId: String, currentUserId: suspend () -> String?): DataResult<Unit> =
        change(userId, currentUserId) { api.cancel() }

    override suspend fun resume(userId: String, currentUserId: suspend () -> String?): DataResult<Unit> =
        change(userId, currentUserId) { api.resume() }

    override suspend fun changePlan(
        userId: String,
        planId: PlanId,
        currentUserId: suspend () -> String?,
    ): DataResult<Unit> = change(userId, currentUserId) { api.changePlan(PlanChangeBody(planId.id)) }

    /** The answer of a change is newer than every question asked before it arrived. */
    private suspend fun change(
        userId: String,
        currentUserId: suspend () -> String?,
        call: suspend () -> SubscriptionResponseDto,
    ): DataResult<Unit> = dataResultOf({ it.toNetworkDataError(errorCodeParser) }) {
        val answer = call()
        keep(userId, currentUserId, answer) { issued.incrementAndGet() }
    }

    private suspend fun keep(
        userId: String,
        currentUserId: suspend () -> String?,
        answer: SubscriptionResponseDto,
        order: () -> Long,
    ) {
        val plan = CurrentPlan(answer.subscription?.toSubscription())
        lock.withLock {
            val number = order()
            if (currentUserId() != userId || number < kept) return
            kept = number
            val before = known.value?.takeIf { it.userId == userId }?.plan
            known.value = Known(userId, plan)
            if (before != null && before.entitlement() != plan.entitlement()) changes.update { it + 1 }
        }
    }

    override suspend fun clear(): DataResult<Unit> = dataResultOf({ DataError.Unexpected(it) }) {
        lock.withLock {
            kept = issued.incrementAndGet()
            known.value = null
        }
    }

    private fun CurrentPlan.entitlement() = subscription?.let { it.planId to it.status }

    private fun SubscriptionDto.toSubscription() = Subscription(
        planId = PlanId.of(planId),
        status = SubscriptionStatus.entries.firstOrNull { it != SubscriptionStatus.UNKNOWN && it.name.lowercase() == status }
            ?: SubscriptionStatus.UNKNOWN,
        currentPeriodStart = Instant.parse(currentPeriodStart),
        currentPeriodEnd = Instant.parse(currentPeriodEnd),
        graceEndsAt = graceEndsAt?.let(Instant::parse),
        nextPlanId = PlanId.of(nextPlanId),
        cardLast4 = cardLast4,
        testMode = testMode,
    )

    private fun PlanDto.toPlan(): SubscriptionPlan? {
        val planId = PlanId.of(id) ?: return null
        val price = priceVnd.number()?.longOrNull ?: return null
        return SubscriptionPlan(planId, price)
    }

    private fun BenefitDto.toBenefit(): PlanBenefit? {
        val benefit = BenefitKey.entries.firstOrNull { it.key == key } ?: return null
        val values = values as? JsonObject ?: return null
        val free = values["free"].number()?.intOrNull ?: return null
        val monthly = values["monthly"].number()?.intOrNull ?: return null
        val yearly = values["yearly"].number()?.intOrNull ?: return null
        val names = (platforms as? JsonArray).orEmpty().mapNotNull { (it as? JsonPrimitive)?.content }
        return PlanBenefit(benefit, names, free, monthly, yearly)
    }

    /** The element when it is a JSON number, not a text that looks like one. */
    private fun JsonElement?.number(): JsonPrimitive? = (this as? JsonPrimitive)?.takeUnless { it.isString }
}
