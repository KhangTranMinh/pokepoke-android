package com.khangtm.pokepoke.feature.payment.impl.domain.usecase

import com.khangtm.pokepoke.feature.payment.impl.domain.currentUserId
import com.khangtm.pokepoke.feature.payment.impl.domain.repository.SubscriptionRepository
import com.khangtm.pokepoke.core.common.AppResult
import com.khangtm.pokepoke.core.common.toAppResult
import com.khangtm.pokepoke.feature.auth.api.ObserveAuthStateUseCase
import javax.inject.Inject

/** Asks the server for the plan of the signed-in user. */
internal interface RefreshSubscriptionUseCase {
    suspend operator fun invoke(): AppResult<Unit>
}

internal class RefreshSubscriptionUseCaseImpl @Inject constructor(
    private val repository: SubscriptionRepository,
    private val observeAuthState: ObserveAuthStateUseCase,
) : RefreshSubscriptionUseCase {
    override suspend fun invoke(): AppResult<Unit> {
        val userId = observeAuthState.currentUserId() ?: return AppResult.Success(Unit)
        return repository.refresh(userId) { observeAuthState.currentUserId() }.toAppResult()
    }
}
