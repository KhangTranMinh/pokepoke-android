package com.khangtm.pokepoke.feature.payment.impl

import com.khangtm.pokepoke.feature.payment.impl.data.remote.PlanChangeBody
import com.khangtm.pokepoke.feature.payment.impl.data.remote.SubscriptionApi
import com.khangtm.pokepoke.feature.payment.impl.data.remote.SubscriptionDto
import com.khangtm.pokepoke.feature.payment.impl.data.remote.SubscriptionResponseDto
import kotlinx.coroutines.CompletableDeferred

/** The plan of the user on the server: [current] is what it answers now; records every call. */
internal class FakeSubscriptionApi : SubscriptionApi {
    val calls = mutableListOf<String>()
    var current: SubscriptionDto? = null

    /** Thrown by the next calls while set. */
    var failWith: Exception? = null

    /** When set, every call waits for it, and then answers what was true when it was made. */
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun subscription() = answer("get")

    override suspend fun cancel() = answer("cancel") { current = current?.copy(status = "canceled") }

    override suspend fun resume() = answer("resume") { current = current?.copy(status = "active") }

    override suspend fun changePlan(body: PlanChangeBody) = answer("change " + body.planId) {
        current = current?.let { it.copy(nextPlanId = body.planId.takeIf { id -> id != it.planId }) }
    }

    private suspend fun answer(call: String, change: () -> Unit = {}): SubscriptionResponseDto {
        calls += call
        failWith?.let { throw it }
        change()
        val answer = SubscriptionResponseDto(current)
        gate?.await()
        return answer
    }

    companion object {
        fun plan(status: String = "active", planId: String = "monthly", testMode: Boolean = false) = SubscriptionDto(
            planId = planId,
            status = status,
            currentPeriodStart = "2027-01-20T08:01:00Z",
            currentPeriodEnd = "2027-02-20T08:01:00Z",
            cardLast4 = "0103",
            testMode = testMode,
        )
    }
}
