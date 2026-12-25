package com.khangtm.pokepoke.feature.credit.api

import com.khangtm.pokepoke.core.common.AppResult
import kotlinx.coroutines.flow.Flow

/** The saved balance of the signed-in user, then each change. `null` when signed out or nothing is saved for this user. */
fun interface ObserveCreditBalanceUseCase {
    operator fun invoke(): Flow<AppResult<CreditBalance?>>
}
