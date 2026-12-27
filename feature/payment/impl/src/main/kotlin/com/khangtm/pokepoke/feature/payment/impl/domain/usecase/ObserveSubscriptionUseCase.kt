package com.khangtm.pokepoke.feature.payment.impl.domain.usecase

import com.khangtm.pokepoke.feature.payment.impl.domain.model.CurrentPlan
import com.khangtm.pokepoke.feature.payment.impl.domain.repository.SubscriptionRepository
import com.khangtm.pokepoke.feature.payment.impl.domain.userId
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** The plan of whoever is signed in now; null until it was asked for. */
internal interface ObserveSubscriptionUseCase {
    operator fun invoke(): Flow<AppResult<CurrentPlan?>>
}

internal class ObserveSubscriptionUseCaseImpl @Inject constructor(
    private val repository: SubscriptionRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
) : ObserveSubscriptionUseCase {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun invoke(): Flow<AppResult<CurrentPlan?>> =
        observeAuthState().map { it.userId() }.distinctUntilChanged().flatMapLatest { userId ->
            if (userId == null) flowOf(AppResult.Success(null)) else repository.observe(userId).toAppResult()
        }.distinctUntilChanged()
}
