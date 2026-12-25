package com.khangtm.pokepoke.feature.credit.api

import com.khangtm.pokepoke.core.common.AppResult

/**
 * Loads the balance from the server and saves it. On failure the saved number stays and is marked stale. Does nothing
 * when signed out.
 */
fun interface RefreshCreditUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}
