package com.khangtm.pokepoke.feature.credit.api

import com.khangtm.pokepoke.core.common.AppResult

/**
 * Saves a `creditBalance` that came with the response of another API (quiz, chatbot, rewards, payment). It is taken as the
 * balance of the user signed in **now** (dropped when signed out), so call it from the scope that made the request and
 * ends with its screen, never from the application scope.
 */
fun interface UpdateCreditBalanceUseCase {
    suspend operator fun invoke(balance: Int): AppResult<Unit>
}
