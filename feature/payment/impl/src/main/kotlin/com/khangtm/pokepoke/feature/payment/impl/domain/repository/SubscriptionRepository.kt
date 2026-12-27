package com.khangtm.pokepoke.feature.payment.impl.domain.repository

import com.khangtm.pokepoke.feature.payment.impl.domain.model.CurrentPlan
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PlanId
import com.khangtm.pokepoke.feature.payment.impl.domain.model.PaymentPlans
import com.khangtm.pokepoke.core.common.DataResult
import kotlinx.coroutines.flow.Flow

/**
 * The plans on sale and the plan of the signed-in user, the last answer kept in memory. An answer is only kept while the
 * user it was asked for is still signed in, and never replaces a newer one.
 */
internal interface SubscriptionRepository {
    suspend fun getPlans(): DataResult<PaymentPlans>

    /** Null until the server was asked about [userId]. */
    fun observe(userId: String): Flow<DataResult<CurrentPlan?>>

    suspend fun refresh(userId: String, currentUserId: suspend () -> String?): DataResult<Unit>

    suspend fun cancel(userId: String, currentUserId: suspend () -> String?): DataResult<Unit>

    suspend fun resume(userId: String, currentUserId: suspend () -> String?): DataResult<Unit>

    /** From the next period on; the current plan drops a waiting change. */
    suspend fun changePlan(userId: String, planId: PlanId, currentUserId: suspend () -> String?): DataResult<Unit>

    /** Grows each time a kept answer has another plan or status than the one before it for the same user. */
    fun observePlanChanges(): Flow<DataResult<Int>>

    val planChangeCount: Int

    /** Counts a change, unless one was counted [since] that count. */
    fun countPlanChange(since: Int)

    suspend fun clear(): DataResult<Unit>
}
