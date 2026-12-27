package com.khangtm.pokepoke.feature.payment.api

import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.flow.Flow

/** The plan of the signed-in user as far as this app already knows it; asks the server nothing. Null = not known. */
fun interface ObserveKnownPlanTierUseCase {
    operator fun invoke(): Flow<AppResult<PlanTier?>>
}
