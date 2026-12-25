package com.khangtm.pokepoke.feature.credit.impl.domain.usecase

import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import com.khangtm.pokepoke.feature.credit.api.CreditBalance
import com.khangtm.pokepoke.feature.credit.api.ObserveCreditBalanceUseCase
import com.khangtm.pokepoke.feature.credit.impl.domain.repository.CreditRepository
import com.khangtm.pokepoke.feature.credit.impl.domain.userId
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalCoroutinesApi::class)
internal class ObserveCreditBalanceUseCaseImpl @Inject constructor(
    private val repository: CreditRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
) : ObserveCreditBalanceUseCase {

    override fun invoke(): Flow<AppResult<CreditBalance?>> =
        observeAuthState()
            .map { it.userId() }
            .distinctUntilChanged()
            .flatMapLatest { userId ->
                if (userId == null) {
                    flowOf(AppResult.Success(null))
                } else {
                    repository.observeBalance(userId).toAppResult()
                }
            }
            .distinctUntilChanged()
}
