package com.khangtm.pokepoke.feature.payment.api

import com.khangtm.pokepoke.core.common.AppResult

/**
 * The plan of the signed-in user, asked from the server. Null = it cannot be told (a plan or status this version does
 * not know): lock nothing then, the server refuses what is not covered.
 */
fun interface GetPlanTierUseCase {
    suspend operator fun invoke(): AppResult<PlanTier?>
}
