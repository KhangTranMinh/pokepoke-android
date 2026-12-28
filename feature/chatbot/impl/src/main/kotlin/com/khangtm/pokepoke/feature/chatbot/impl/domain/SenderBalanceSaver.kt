package com.khangtm.pokepoke.feature.chatbot.impl.domain

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.DataResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.AuthState
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.credit.api.UpdateCreditBalanceUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Saves the `creditBalance` of a chatbot response, so the Me tab shows it too. */
internal class SenderBalanceSaver @Inject constructor(
    private val observeAuthState: ObserveAuthStateUseCase,
    private val updateCreditBalance: UpdateCreditBalanceUseCase,
) {
    suspend fun <T> saving(balanceOf: (T) -> Int, request: suspend () -> DataResult<T>): AppResult<T> {
        val sender = currentUserId()
        val result = request()
        // Another user by now: this balance is not theirs.
        if (result is DataResult.Success && sender != null && sender == currentUserId()) {
            updateCreditBalance(balanceOf(result.value))
        }
        return result.toAppResult()
    }

    private suspend fun currentUserId(): String? =
        ((observeAuthState().first() as? AppResult.Success)?.value as? AuthState.LoggedIn)?.session?.userId
}
