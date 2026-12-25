package com.khangtm.pokepoke.feature.credit.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.credit.api.RefreshCreditUseCase
import com.khangtm.pokepoke.feature.credit.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.credit.impl.domain.repository.CreditRepository
import javax.inject.Inject

internal class RefreshCreditUseCaseImpl @Inject constructor(
    private val repository: CreditRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
) : RefreshCreditUseCase {
    override suspend fun invoke(): AppResult<Unit> =
        repository.refreshBalance { observeAuthState.currentUserId() }.toAppResult()
}
