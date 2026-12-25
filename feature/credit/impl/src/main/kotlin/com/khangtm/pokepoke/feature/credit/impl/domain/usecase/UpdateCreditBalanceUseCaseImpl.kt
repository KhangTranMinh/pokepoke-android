package com.khangtm.pokepoke.feature.credit.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.credit.api.UpdateCreditBalanceUseCase
import com.khangtm.pokepoke.feature.credit.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.credit.impl.domain.repository.CreditRepository
import javax.inject.Inject

internal class UpdateCreditBalanceUseCaseImpl @Inject constructor(
    private val repository: CreditRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
) : UpdateCreditBalanceUseCase {
    override suspend fun invoke(balance: Int): AppResult<Unit> =
        repository.updateBalance(balance) { observeAuthState.currentUserId() }.toAppResult()
}
