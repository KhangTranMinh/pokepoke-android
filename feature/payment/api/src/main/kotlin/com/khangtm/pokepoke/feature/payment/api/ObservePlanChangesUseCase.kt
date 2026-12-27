package com.khangtm.pokepoke.feature.payment.api

import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.flow.Flow

/**
 * A count that grows when the app learns that the plan is not what it was: a plan payment ended, or the subscription
 * read again differs. Whoever shows something by plan asks the server again then.
 */
fun interface ObservePlanChangesUseCase {
    operator fun invoke(): Flow<AppResult<Int>>
}
